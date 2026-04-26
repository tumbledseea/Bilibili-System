import requests
import pandas as pd  # 保存csv文件
import os  # 判断文件是否存在
from time import sleep  # 设置等待，防止反爬
import random  # 生成随机数
import time
import requests
import pandas as pd
cookies = {
    'SESSDATA': os.getenv('BILIBILI_SESSDATA', ''),
    'bili_jct': os.getenv('BILIBILI_BILI_JCT', ''),
}

headers = {
    'authority': 'www.bilibili.com',
    'accept': 'text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7',
    'accept-language': 'zh-CN,zh;q=0.9',
    'cache-control': 'max-age=0',
    'referer': 'https://search.bilibili.com/all?keyword=%E5%93%94%E5%93%A9%E5%93%94%E5%93%A9%E5%9B%BE%E8%A1%A8&from_source=webtop_search&spm_id_from=333.1007&search_source=5',
    'sec-ch-ua': '"Chromium";v="122", "Not(A:Brand";v="24", "Google Chrome";v="122"',
    'sec-ch-ua-mobile': '?0',
    'sec-ch-ua-platform': '"Windows"',
    'sec-fetch-dest': 'document',
    'sec-fetch-mode': 'navigate',
    'sec-fetch-site': 'same-origin',
    'sec-fetch-user': '?1',
    'upgrade-insecure-requests': '1',
    'user-agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.6261.95 Safari/537.36',
}

def trans_date(v_timestamp):
    """10位时间戳转换为时间字符串"""
    timeArray = time.localtime(v_timestamp)
    otherStyleTime = time.strftime("%Y-%m-%d %H:%M:%S", timeArray)
    return otherStyleTime


def bv2av(bid):
    """把哔哩哔哩视频的bv号转成av号"""
    url = 'https://api.bilibili.com/x/web-interface/view?bvid={}'.format(bid)
    r = requests.get(url, headers=headers,cookies=cookies)
    j_data = r.json()
    aid = j_data['data']['aid']
    print(bid, aid)
    return aid


def get_comment(v_aid, v_bid,v_title,v_tag1,v_tag2):
    """
    爬取B站评论数据
    :param v_aid: B站视频的aid号
    :param v_bid: B站视频的bid号
    :return: None
    """
    # 循环页码爬取评论
    try:
        for i in range(max_page):
            try:
                sleep(random.uniform(0, 1))  # 随机等待，防止反爬
                url = "https://api.bilibili.com/x/v2/reply/main?csrf=bf9a78c05400af2f7bdac7947b836cc8&mode=3&next={}&oid={}&plat=1&type=1".format(i, v_aid)  # 请求地址
                # print(url)
                response = requests.get(url, headers=headers,cookies=cookies )  # 发送请求
                data_list = response.json()['data']['replies']  # 解析评论数据
                if len(data_list)==0:
                    return
                    # continue
                else:
                    print('正在爬取B站评论[{}]: 第{}页,共{}条评论'.format(bid, i + 1, len(data_list)))
                    comment_list = []  # 评论内容
                    location_list = []  # IP属地
                    time_list = []  # 评论时间
                    user_list = []  # 评论作者
                    like_list = []  # 点赞数
                    # 循环爬取每一条评论数据
                    try:
                        for a in data_list:
                            # 评论内容
                            comment = a['content']['message']
                            comment_list.append(comment)
                            # IP属地
                            try:
                                location = a['reply_control']['location']
                            except:
                                location = ""
                            location_list.append(location.replace("IP属地：", ""))
                            # 评论时间
                            time = trans_date(a['ctime'])
                            time_list.append(time)
                            # 评论作者
                            user = a['member']['uname']
                            user_list.append(user)
                            # 点赞数
                            like = a['like']
                            like_list.append(like)
                        # 把列表拼装为DataFrame数据
                        df = pd.DataFrame({
                            '视频标题':v_title,
                            '标签':v_tag1,
                            '类型':v_tag2,
                            '视频链接': 'https://www.bilibili.com/video/' + v_bid,
                            # '评论页码': (i + 1),
                            '评论作者': user_list,
                            '评论时间': time_list,
                            'IP属地': location_list,
                            '点赞数': like_list,
                            '评论内容': comment_list,
                        })
                    except:
                        pass
                    if os.path.exists(outfile):
                        header = False
                    else:
                        header = True
                    # 把评论数据保存到csv文件
                    df.to_csv(outfile, mode='a+', encoding='utf_8_sig', index=False, header=header)
            except Exception as e:
                    print('爬评论发生异常: {}，继续..'.format(str(e)))
    except:pass
            
if __name__ == '__main__':
    print('爬虫开始执行！')
    df=pd.read_excel(r'./spider/b站视频url.xlsx')
    df.dropna(inplace=True)
    # 将爬取到的url链接放进爬虫循环里面
    bid_list = df['bvid'].values.tolist()
    title_list = df['标题'].values.tolist()
    tag_list1=df['标签'].values.tolist()
    tag_list2=df['类型'].values.tolist()
    # 评论最大爬取页（每页20条评论）
    max_page = 2
    # 获取当前时间戳
    now = time.strftime("%Y%m%d%H%M%S", time.localtime())
    # 输出文件名
    outfile = './spider/评论/b站评论_{}.csv'.format(now)
    # 循环爬取这几个视频的评论
    for bid, title,tag1,tag2 in zip(bid_list, title_list,tag_list1,tag_list2):
        # 转换aid
        aid = bv2av(bid=bid)
        # 爬取评论
        get_comment(v_aid=aid, v_bid=bid, v_title=title,v_tag1=tag1,v_tag2=tag2)
    print('爬虫正常结束！')
    # 去除重复
    df = pd.read_csv(outfile)
    # 去重
    df.drop_duplicates(subset=['评论作者','评论时间','评论内容'], inplace=True, keep='first')
    # 再次保存csv文件
    df.to_csv('./spider/评论/去重后_评论' + outfile, index=False, encoding='utf_8_sig')
    print('数据清洗完成')
