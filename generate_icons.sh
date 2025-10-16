#!/bin/bash

# Android 图标生成脚本
# 使用方法: 将您的图标保存为 source_icon.png，然后运行此脚本

echo "🎨 Android 图标生成工具"
echo "=========================="

SOURCE_IMAGE="source_icon.png"

if [ ! -f "$SOURCE_IMAGE" ]; then
    echo "❌ 错误: 找不到源图片 $SOURCE_IMAGE"
    echo "请将您的图标图片保存为 source_icon.png 在项目根目录"
    exit 1
fi

echo "✅ 找到源图片: $SOURCE_IMAGE"

# 获取图片信息
echo ""
echo "📊 源图片信息:"
sips -g pixelWidth -g pixelHeight "$SOURCE_IMAGE"

# Android 图标尺寸定义
declare -A DENSITIES=(
    ["mdpi"]=48
    ["hdpi"]=72
    ["xhdpi"]=96
    ["xxhdpi"]=144
    ["xxxhdpi"]=192
)

# 创建临时目录
TEMP_DIR="temp_icons"
mkdir -p "$TEMP_DIR"

echo ""
echo "🔄 开始生成不同分辨率的图标..."

# 生成所有密度的图标
for density in "${!DENSITIES[@]}"; do
    size=${DENSITIES[$density]}
    output_dir="app/src/main/res/mipmap-$density"
    
    echo ""
    echo "📱 生成 $density 图标 (${size}x${size})..."
    
    # 生成主图标
    sips -z $size $size "$SOURCE_IMAGE" --out "$TEMP_DIR/ic_launcher_${density}.png" > /dev/null 2>&1
    
    if [ $? -eq 0 ]; then
        cp "$TEMP_DIR/ic_launcher_${density}.png" "$output_dir/ic_launcher.png"
        cp "$TEMP_DIR/ic_launcher_${density}.png" "$output_dir/ic_launcher_foreground.png"
        cp "$TEMP_DIR/ic_launcher_${density}.png" "$output_dir/ic_launcher_monochrome.png"
        echo "   ✅ $density 图标已生成"
    else
        echo "   ❌ $density 图标生成失败"
    fi
done

# 生成透明背景
echo ""
echo "🎨 生成透明背景图层..."
for density in "${!DENSITIES[@]}"; do
    size=${DENSITIES[$density]}
    output_dir="app/src/main/res/mipmap-$density"
    
    # 创建纯色背景 (使用深色背景)
    # sips 不支持创建新图片，所以我们复制主图标作为背景
    cp "$output_dir/ic_launcher.png" "$output_dir/ic_launcher_background.png"
done

echo ""
echo "🧹 清理临时文件..."
rm -rf "$TEMP_DIR"

echo ""
echo "✅ 所有图标已生成完成！"
echo ""
echo "📍 图标位置:"
echo "   - app/src/main/res/mipmap-mdpi/"
echo "   - app/src/main/res/mipmap-hdpi/"
echo "   - app/src/main/res/mipmap-xhdpi/"
echo "   - app/src/main/res/mipmap-xxhdpi/"
echo "   - app/src/main/res/mipmap-xxxhdpi/"
echo ""
echo "💡 提示: 如果需要更精细的控制，建议使用 Android Studio 的 Image Asset Studio"

