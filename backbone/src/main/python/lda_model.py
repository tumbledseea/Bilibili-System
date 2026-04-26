import jieba
import pandas as pd
import numpy as np
from gensim import corpora, models
import json
from typing import List, Dict
import os
import sys
import logging
import pyLDAvis
import pyLDAvis.gensim_models
import warnings
warnings.filterwarnings("ignore")  # 忽略警告信息

# 配置日志
logging.basicConfig(level=logging.INFO,
                   format='%(asctime)s - %(levelname)s - %(message)s')

class LDAAnalyzer:
    def __init__(self):
        self.dictionary = None
        self.corpus = None
        self.lda_model = None
        self.texts = None
        self.stopwords = set()
        # 获取当前脚本所在目录
        self.script_dir = os.path.dirname(os.path.abspath(__file__))
        # 获取项目根目录
        self.project_dir = os.path.abspath(os.path.join(self.script_dir, '..'))
        self._load_stopwords()

    def _load_stopwords(self):
        """加载停用词"""
        stopwords_path = os.path.join(self.project_dir, 'resources', 'static', 'stop_words.txt')
        try:
            if os.path.exists(stopwords_path):
                with open(stopwords_path, 'r', encoding='utf-8') as f:
                    self.stopwords = set([line.strip() for line in f])
                logging.info(f"Loaded {len(self.stopwords)} stopwords from {stopwords_path}")
            else:
                logging.warning(f"Stopwords file not found at {stopwords_path}")
                self.stopwords = set()
        except Exception as e:
            logging.error(f"Error loading stopwords: {str(e)}")
            self.stopwords = set()

    def preprocess_text(self, text: str) -> List[str]:
        """文本预处理：分词并去除停用词"""
        try:
            words = jieba.cut(text)
            return [word for word in words if word not in self.stopwords and len(word.strip()) > 1]
        except Exception as e:
            logging.error(f"Error preprocessing text: {str(e)}")
            return []

    def generate_visualization(self):
        """生成LDA可视化HTML文件"""
        try:
            # 使用项目的static目录
            output_dir = os.path.join(self.project_dir, 'resources', 'static')
            logging.info(f"Using output directory: {output_dir}")
            
            # 准备可视化数据
            vis_data = pyLDAvis.gensim_models.prepare(
                self.lda_model, 
                self.corpus,
                self.dictionary,
                mds='mmds',  # 使用 mmds 算法，通常效果更好
                sort_topics=False  # 保持主题原始顺序
            )
            
            # 确保输出目录存在
            os.makedirs(output_dir, exist_ok=True)
            
            # 生成可视化HTML文件
            output_path = os.path.join(output_dir, 'lda_vis.html')
            pyLDAvis.save_html(vis_data, output_path)
            
            logging.info(f"Visualization saved to: {output_path}")
            return output_path
            
        except Exception as e:
            logging.error(f"Error generating visualization: {str(e)}")
            raise

    def fit_transform(self, texts: List[str], num_topics: int):
        """训练LDA模型并转换文本"""
        try:
            logging.info(f"Starting LDA analysis with {len(texts)} documents and {num_topics} topics")
            
            self.texts = texts
            # 预处理所有文本
            processed_texts = [self.preprocess_text(text) for text in texts]
            logging.info(f"Completed text preprocessing")
            
            # 创建词典
            self.dictionary = corpora.Dictionary(processed_texts)
            logging.info(f"Created dictionary with {len(self.dictionary)} terms")
            
            # 创建文档-词项矩阵
            self.corpus = [self.dictionary.doc2bow(text) for text in processed_texts]
            logging.info("Created document-term matrix")
            
            # 训练LDA模型
            self.lda_model = models.LdaModel(
                corpus=self.corpus,
                id2word=self.dictionary,
                num_topics=num_topics,
                random_state=42,
                update_every=1,
                chunksize=100,
                passes=10,
                alpha='auto',
                per_word_topics=True
            )
            logging.info("LDA model training completed")
            
            # 生成可视化
            self.generate_visualization()
            
            return self._get_results()
        except Exception as e:
            logging.error(f"Error in fit_transform: {str(e)}")
            raise

    def _get_results(self) -> Dict:
        """获取LDA分析结果"""
        try:
            logging.info("Generating results")
            
            # 1. 获取主题分布
            topic_distribution = []
            topic_sums = np.zeros(self.lda_model.num_topics)
            
            for bow in self.corpus:
                topic_probs = dict(self.lda_model.get_document_topics(bow))
                for topic_id, prob in topic_probs.items():
                    topic_sums[topic_id] += prob
            
            total_sum = sum(topic_sums)
            for topic_id, sum_prob in enumerate(topic_sums):
                topic_distribution.append({
                    "topicName": f"主题{topic_id + 1}",
                    "proportion": float(sum_prob / total_sum)
                })
            logging.info("Generated topic distribution")

            # 2. 获取每个主题的关键词
            topic_words = []
            for topic_id in range(self.lda_model.num_topics):
                words = self.lda_model.show_topic(topic_id, topn=50)
                topic_words.append([
                    {"term": word, "weight": float(weight)}
                    for word, weight in words
                ])
            logging.info("Generated topic words")

            # 3. 获取文档-主题分布
            document_topics = []
            for idx, (text, bow) in enumerate(zip(self.texts, self.corpus)):
                topic_probs = dict(self.lda_model.get_document_topics(bow))
                topic_proportions = {
                    f"主题{topic_id + 1}": float(prob)
                    for topic_id, prob in topic_probs.items()
                }
                
                # 找出主导主题
                dominant_topic = max(topic_probs.items(), key=lambda x: x[1])[0]
                
                document_topics.append({
                    "documentId": str(idx),
                    "content": text[:100] + "..." if len(text) > 100 else text,
                    "topicProportions": topic_proportions,
                    "dominantTopic": f"主题{dominant_topic + 1}"
                })
            logging.info("Generated document topics")

            results = {
                "topicDistribution": topic_distribution,
                "topicWords": topic_words,
                "documentTopics": document_topics
            }
            logging.info("Results generation completed")
            return results
            
        except Exception as e:
            logging.error(f"Error in _get_results: {str(e)}")
            raise

if __name__ == "__main__":
    try:
        if len(sys.argv) != 4:
            logging.error("Invalid number of arguments")
            print("Usage: python lda_model.py <num_topics> <input_file> <output_file>")
            sys.exit(1)
        
        num_topics = int(sys.argv[1])
        input_file = sys.argv[2]
        output_file = sys.argv[3]
        
        logging.info(f"Starting LDA analysis with parameters:")
        logging.info(f"num_topics: {num_topics}")
        logging.info(f"input_file: {input_file}")
        logging.info(f"output_file: {output_file}")
        
        # 检查输入文件是否存在
        if not os.path.exists(input_file):
            logging.error(f"Input file does not exist: {input_file}")
            sys.exit(2)
        
        # 从文件读取评论数据
        with open(input_file, 'r', encoding='utf-8') as f:
            comments = json.load(f)
        logging.info(f"Loaded {len(comments)} comments from input file")
        
        analyzer = LDAAnalyzer()
        results = analyzer.fit_transform(comments, num_topics)
        
        # 将结果写入文件
        with open(output_file, 'w', encoding='utf-8') as f:
            json.dump(results, f, ensure_ascii=False, indent=2)
        logging.info(f"Results written to output file: {output_file}")
        
    except Exception as e:
        logging.error(f"Error in main: {str(e)}")
        sys.exit(2) 