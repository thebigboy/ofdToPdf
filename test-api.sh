#!/bin/bash

# API测试脚本示例

echo "OFD转PDF API测试脚本"
echo "====================="

# 检查服务是否运行
echo "1. 检查服务状态..."
curl -s http://localhost:8080/api/convert/health
echo ""
echo ""

# 测试文件转换（需要提供OFD文件路径）
if [ "$1" != "" ]; then
    echo "2. 转换OFD文件: $1"
    curl -X POST \
         -H "Content-Type: multipart/form-data" \
         -F "file=@$1" \
         http://localhost:8080/api/convert/ofd-to-pdf \
         --output converted_$(date +%Y%m%d_%H%M%S).pdf

    if [ $? -eq 0 ]; then
        echo "✓ 转换成功！PDF文件已保存"
    else
        echo "✗ 转换失败"
    fi
else
    echo "2. 使用方法:"
    echo "   ./test-api.sh /path/to/your/file.ofd"
    echo ""
    echo "   或者使用curl命令："
    echo "   curl -X POST \\"
    echo "        -H 'Content-Type: multipart/form-data' \\"
    echo "        -F 'file=@your-file.ofd' \\"
    echo "        http://localhost:8080/api/convert/ofd-to-pdf \\"
    echo "        --output converted.pdf"
fi

echo ""
echo "更多信息请访问: http://localhost:8080/swagger-ui.html"