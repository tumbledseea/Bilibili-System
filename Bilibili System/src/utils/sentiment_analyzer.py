import sys
from snownlp import SnowNLP

def get_sentiment_category(text):
    if not text or text.isspace():
        return "neutral"  # Or handle as an error/unknown

    s = SnowNLP(text)
    sentiment_score = s.sentiments

    if sentiment_score > 0.65:
        return "positive"
    elif sentiment_score < 0.35:
        return "negative"
    else:
        return "neutral"

if __name__ == "__main__":
    # Expect text as the first command-line argument
    if len(sys.argv) > 1:
        input_text = sys.argv[1]
        category = get_sentiment_category(input_text)
        print(category)
    else:
        # Handle cases where no text is provided, or provide a default/error
        print("neutral") # Default to neutral if no input, or could be an error message