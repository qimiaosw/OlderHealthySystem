# 健康数据分析示例脚本
import sys
import json

# 从命令行参数获取数据
if __name__ == "__main__":
    try:
        # 解析输入参数
        input_data = json.loads(sys.argv[1]) if len(sys.argv) > 1 else {}

        # 执行分析逻辑
        result = {
            "status": "success",
            "analysis": "Sample health analysis result",
            "input_received": input_data
        }

        # 输出结果（将被Java程序捕获）
        print(json.dumps(result))
    except Exception as e:
        # 输出错误信息
        print(json.dumps({"status": "error", "message": str(e)}))
        sys.exit(1)
