import pandas as pd  # 保存csv文件
import os  # 判断文件是否存在
from time import sleep  # 设置等待，防止反爬
import random  # 生成随机数
import time
import requests
import pandas as pd
import pymysql
from sqlalchemy import types
# print(os.getcwd())
results = []
def ts_to_str_date(ts: int, ts_format: str = "%Y-%m-%d %H:%M:%S"):
    """
    时间戳转文本时间
    :param ts:
    :param ts_format:
    :return:
    """
    return time.strftime(ts_format, time.localtime(int(ts)))

def main(keywords):
    #定义请求头和cookies
    cookies = {
        'SESSDATA': os.getenv('BILIBILI_SESSDATA', ''),
        'bili_jct': os.getenv('BILIBILI_BILI_JCT', ''),
    }

    headers = {
        'accept': '*/*',
        'accept-language': 'zh-CN,zh;q=0.9',
        'origin': 'https://search.bilibili.com',
        'priority': 'u=1, i',
        'referer': 'https://search.bilibili.com/all?vt=73833726&keyword=%E5%BE%8B%E6%94%BF%E8%8B%B1%E9%9B%84&search_source=1&page=3&o=48',
        'sec-ch-ua': '"Not A(Brand";v="8", "Chromium";v="132", "Google Chrome";v="132"',
        'sec-ch-ua-mobile': '?0',
        'sec-ch-ua-platform': '"Windows"',
        'sec-fetch-dest': 'empty',
        'sec-fetch-mode': 'cors',
        'sec-fetch-site': 'same-site',
        'user-agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Safari/537.36',
    }


    try:
        for keyword in keywords:  # 遍历关键词列表
            print(f">>> 正在获取关键词 '{keyword}' 的数据")
            try:
                for page in range(1, 6):
                    print(f">>> 正在获取第{page}页")
                    params = {
                        'category_id': '',
                        'search_type': 'video',
                        'ad_resource': '5654',  
                        '__refresh__': 'true',
                        '_extra': '',
                        'context': '',
                        'page': str(page),
                        'page_size': '42',
                        'from_source': '',
                        'from_spmid': '333.337',
                        'platform': 'pc',
                        'highlight': '1',
                        'single_column': '0',
                        'keyword': keyword,
                        # 'qv_id': '9XZOZDkDPGa7j0hHEaJYgQaLtLnw2Ary',
                        # 'ad_resource': '5654',
                        'source_tag': '3',
                        'category_id': '',
                        'search_type': 'video',
                        'dynamic_offset': (page - 1)*30,
                        # 'w_rid': '5a7cd73ffc39adf2f2b2cecc81891893',
                        'wts': str(time.time() * 1000),
                    }

                    response = requests.get(
                        'https://api.bilibili.com/x/web-interface/wbi/search/type',
                        params=params,
                        cookies=cookies,
                        headers=headers,
                    ).json()
                    datas = response['data']['result']
                    for data in datas:
                        result = {
                            '标题': data['title'].replace('<em class="keyword">', '').replace('</em>', ''),  # 标题
                            '标签': data['tag'],  # 标题
                            '类型': data['typename'],  # 标题
                            '作者': data['author'],  # 作者
                            '作者id': data['mid'],  # 作者id
                            '视频描述': data['description'],  # 作者id
                            '发布时间': ts_to_str_date(data['pubdate']),  # 发布时间
                            '发送时间': ts_to_str_date(data['senddate']),  # 发布时间
                            '链接': data['arcurl'],
                            '播放量': data['play'],  # 播放量
                            '弹幕数': data['danmaku'],  # 弹幕数
                            '评论数': data['review'],  # 评论数
                            '收藏数': data['favorites'],  # 收藏数
                            '点赞数': data['like'],  # 点赞数
                            '评分': data['rank_offset'],  # 评分
                            '视频时长': data['duration'],  # 视频时长
                            'aid': data['aid'],  # aid
                            'bvid': data['bvid'],  # bvid
                        }
                        print(result)
                        results.append(result)
            except:pass
    except:pass
    df = pd.DataFrame(results)  # 转换为DataFrame
    df.to_excel('./spider/b站视频url.xlsx', index=False)  # 导出为Excel文件


def save_to_sql(df):
    # 建立数据库连接
    connection = pymysql.connect(
        host=os.getenv('MYSQL_HOST', 'localhost'),
        user=os.getenv('MYSQL_USER', 'root'),
        password=os.getenv('MYSQL_PASSWORD', ''),
        database=os.getenv('MYSQL_DATABASE', 'bilibili_review')
    )

    # 创建游标
    cursor = connection.cursor()
        #将相关字段进行转换
    df.drop_duplicates(subset=['标题'], inplace=True)
    df['类型'] = df['类型'].astype(str)
    df['作者'] = df['作者'].astype(str)

    df['视频描述'] = df['视频描述'].astype(str)
    df['类型'] = df['类型'].astype(str)
    df['链接'] = df['链接'].astype(str)
    df['视频时长'] = df['视频时长'].astype(str)
    df['发布时间'] = pd.to_datetime(df['发布时间'])
    df['发送时间'] = pd.to_datetime(df['发送时间'])

    df['bvid'] = df['bvid'].astype(str)
    df['标题'] = df['标题'].astype(str)
    df['标签'] = df['标签'].fillna('')
    df['标签'] = df['标签'].astype(str)
    df = df.fillna('')
    

    # 插入数据
    for _, row in df.iterrows():
        insert_sql = """
        INSERT INTO videos (
            title,tags , category,author,author_id,description,
            publish_time,send_time,url,view_count,danmu_count,comment_count,
            favorite_count,like_count,score,duration,aid,bvid
        ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s,%s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        cursor.execute(insert_sql, tuple(row))

    # 提交并关闭
    connection.commit()
    connection.close()


if __name__ == '__main__':
    #这边是用一个词表去搜视频
    keyword_list = ["中美关系","特朗普","中国"]
    main(keyword_list)
    df = pd.read_excel('./spider/b站视频url.xlsx')
    save_to_sql(df)
    
