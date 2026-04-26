import pandas as pd
import os
import pymysql
from snownlp import SnowNLP
import jieba
import numpy as np
from datetime import datetime


def get_db_config():
    return {
        'host': os.getenv('MYSQL_HOST', 'localhost'),
        'user': os.getenv('MYSQL_USER', 'root'),
        'password': os.getenv('MYSQL_PASSWORD', ''),
        'database': os.getenv('MYSQL_DATABASE', 'bilibili_review'),
        'charset': 'utf8mb4',
    }

# 设置文件夹路径
folder_path = r'./spider/评论'

# 初始化一个空的DataFrame，用于存储合并后的数据
merged_df = pd.DataFrame()

# 遍历文件夹中的所有文件q
for filename in os.listdir(folder_path):
    # 检查文件是否以'.xlsx'或'.xls'结尾
    if filename.endswith(('.csv')) or filename.endswith(('.xlsx')):
        # 构造完整的文件路径
        file_path = os.path.join(folder_path, filename)
        # 读取Excel文件
        if filename.endswith(('.csv')):
            df = pd.read_csv(file_path)
        else:
            df = pd.read_excel(file_path)
        # 将读取的数据追加到merged_df中
        merged_df = pd.concat([merged_df, df], ignore_index=True)

df = merged_df.copy()
# 数据处理
df.drop_duplicates(inplace=True)
# 将相关字段进行转换
df['评论内容'] = df['评论内容'].astype(str)
df['标签'] = df['标签'].fillna('')
df['标签'] = df['标签'].astype(str)
df['评论内容'] = df['评论内容'].fillna('')
df['评论时间'] = pd.to_datetime(df['评论时间'])

df1 = df.copy()
df1.drop_duplicates(subset=['评论内容'], inplace=True)
df1.to_excel(r'./spider/处理后的评论数据.xlsx', index=False)


def clean_data_for_mysql(value):
    """清理数据，将NaN转换为None，处理其他MySQL不支持的数据类型"""
    if pd.isna(value) or value is None:
        return None
    elif isinstance(value, (pd.Timestamp, datetime)):
        return value.strftime('%Y-%m-%d %H:%M:%S')
    elif isinstance(value, (np.integer)):
        return int(value)
    elif isinstance(value, (np.floating)):
        return float(value)
    else:
        return str(value) if not isinstance(value, (str, int, float)) else value


def comments_save_to_sql(df):
    jieba.load_userdict(r'./spider/词库/词库.txt')
    df['评论内容'] = df['评论内容'].astype(str)

    with open(r'./spider/词库/stop_words.utf8', 'r', encoding='utf-8') as f:
        stw = f.read()
    stw = stw.split()

    def get_moods(x):
        return SnowNLP(x).sentiments

    df['情感得分'] = df['评论内容'].apply(get_moods)

    def classify_sentiment(value):
        if value >= 0.55:
            return '正面'
        elif value <= 0.25:
            return '负面'
        else:
            return '中性'

    df['情感类型'] = df['情感得分'].apply(classify_sentiment)

    # 建立数据库连接
    connection = pymysql.connect(**get_db_config())

    try:
        # 创建游标
        cursor = connection.cursor()

        # 插入数据
        for _, row in df.iterrows():
            # 清理每一行的数据
            cleaned_row = [clean_data_for_mysql(value) for value in row]

            insert_sql = """
                         INSERT INTO comments (video_title, video_tags, video_category, video_link, comment_author, \
                                               comment_time, ip_location, like_count, comment_content, sentiment, \
                                               sentiment_category) \
                         VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s) \
                         """
            cursor.execute(insert_sql, cleaned_row)

        # 提交
        connection.commit()
        print("评论数据存入成功！")

    except Exception as e:
        print(f"发生错误: {e}")
        connection.rollback()
    finally:
        connection.close()


def urls_save_to_sql(df):
    # 数据处理
    df.drop_duplicates(subset=['标题'], inplace=True)
    df = df.fillna('')

    # 类型转换
    df['类型'] = df['类型'].astype(str)
    df['作者'] = df['作者'].astype(str)
    df['视频描述'] = df['视频描述'].astype(str)
    df['类型'] = df['类型'].astype(str)
    df['链接'] = df['链接'].astype(str)
    df['视频时长'] = df['视频时长'].astype(str)
    df['bvid'] = df['bvid'].astype(str)
    df['标题'] = df['标题'].astype(str)
    df['标签'] = df['标签'].fillna('')
    df['标签'] = df['标签'].astype(str)
    df = df.dropna().drop_duplicates(subset=['bvid'])
    df = df[~df['发布时间'].astype(str).str.contains('1970')]

    # 日期处理
    df['发布时间'] = pd.to_datetime(df['发布时间'], errors='coerce')
    df['发送时间'] = pd.to_datetime(df['发送时间'], errors='coerce')

    # 建立数据库连接
    connection = pymysql.connect(**get_db_config())

    try:
        # 创建游标
        cursor = connection.cursor()

        # 插入数据
        for _, row in df.iterrows():
            # 清理每一行的数据
            cleaned_row = [clean_data_for_mysql(value) for value in row]

            insert_sql = """
                         INSERT INTO videos (title, tags, category, author, author_id, description, \
                                             publish_time, send_time, url, view_count, danmu_count, comment_count, \
                                             favorite_count, like_count, score, duration, aid, bvid) \
                         VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s) \
                         """
            cursor.execute(insert_sql, cleaned_row)

        # 提交
        connection.commit()
        print("网页数据存入成功！")

    except Exception as e:
        print(f"发生错误: {e}")
        connection.rollback()
    finally:
        connection.close()


if __name__ == "__main__":
    try:
        df1 = pd.read_excel(r'./spider/b站视频url.xlsx')
        df2 = pd.read_excel(r'./spider/处理后的评论数据.xlsx')

        # 检查列名是否匹配
        print("视频数据列名:", df1.columns.tolist())
        print("评论数据列名:", df2.columns.tolist())

        urls_save_to_sql(df1)
        comments_save_to_sql(df2)
        print("视频与评论存入数据库完成！")
    except Exception as e:
        print(f"主程序错误: {e}")
