#!/usr/bin/env python3
"""
Android 应用图标生成器
自动生成所有分辨率的应用图标
"""

import os
import sys
from PIL import Image, ImageDraw, ImageFilter
from pathlib import Path

# Android 图标尺寸定义
ICON_SIZES = {
    'mdpi': 48,
    'hdpi': 72,
    'xhdpi': 96,
    'xxhdpi': 144,
    'xxxhdpi': 192
}

def create_rounded_mask(size, radius_percent=0.25):
    """创建圆角蒙版"""
    mask = Image.new('L', (size, size), 0)
    draw = ImageDraw.Draw(mask)
    radius = int(size * radius_percent)
    draw.rounded_rectangle([(0, 0), (size, size)], radius=radius, fill=255)
    return mask

def generate_icon(source_path, output_base_dir):
    """生成所有密度的图标"""
    
    print(f"📖 读取源图片: {source_path}")
    
    try:
        # 打开源图片
        source_img = Image.open(source_path)
        
        # 转换为RGBA模式
        if source_img.mode != 'RGBA':
            source_img = source_img.convert('RGBA')
        
        print(f"   源图片尺寸: {source_img.size}")
        print(f"   源图片模式: {source_img.mode}")
        
    except Exception as e:
        print(f"❌ 无法读取图片: {e}")
        return False
    
    print("\n🔄 开始生成图标...")
    
    for density, size in ICON_SIZES.items():
        output_dir = Path(output_base_dir) / f"mipmap-{density}"
        output_dir.mkdir(parents=True, exist_ok=True)
        
        print(f"\n📱 生成 {density} 密度图标 ({size}x{size})")
        
        try:
            # 生成主图标 (ic_launcher.png)
            icon = source_img.copy()
            icon.thumbnail((size, size), Image.Resampling.LANCZOS)
            
            # 如果缩略图小于目标尺寸，创建一个居中的版本
            if icon.size != (size, size):
                final_icon = Image.new('RGBA', (size, size), (0, 0, 0, 0))
                paste_x = (size - icon.size[0]) // 2
                paste_y = (size - icon.size[1]) // 2
                final_icon.paste(icon, (paste_x, paste_y))
                icon = final_icon
            
            # 保存主图标
            icon_path = output_dir / "ic_launcher.png"
            icon.save(icon_path, 'PNG')
            print(f"   ✅ ic_launcher.png")
            
            # 生成前景图标 (ic_launcher_foreground.png)
            # 前景需要更大，占 108dp 中的 72dp，比例约为 66.7%
            foreground_size = int(size * 1.5)  # 放大以适应 adaptive icon
            foreground = source_img.copy()
            foreground.thumbnail((foreground_size, foreground_size), Image.Resampling.LANCZOS)
            
            # 居中放置
            final_foreground = Image.new('RGBA', (size, size), (0, 0, 0, 0))
            if foreground.size[0] <= size and foreground.size[1] <= size:
                paste_x = (size - foreground.size[0]) // 2
                paste_y = (size - foreground.size[1]) // 2
            else:
                # 如果太大，就缩小
                foreground.thumbnail((size, size), Image.Resampling.LANCZOS)
                paste_x = (size - foreground.size[0]) // 2
                paste_y = (size - foreground.size[1]) // 2
            
            final_foreground.paste(foreground, (paste_x, paste_y))
            foreground_path = output_dir / "ic_launcher_foreground.png"
            final_foreground.save(foreground_path, 'PNG')
            print(f"   ✅ ic_launcher_foreground.png")
            
            # 生成背景图标 (ic_launcher_background.png)
            # 使用渐变背景 (深蓝紫色)
            background = Image.new('RGBA', (size, size), (45, 55, 72, 255))
            background_path = output_dir / "ic_launcher_background.png"
            background.save(background_path, 'PNG')
            print(f"   ✅ ic_launcher_background.png")
            
            # 生成单色图标 (ic_launcher_monochrome.png)
            monochrome = icon.convert('L').convert('RGBA')
            monochrome_path = output_dir / "ic_launcher_monochrome.png"
            monochrome.save(monochrome_path, 'PNG')
            print(f"   ✅ ic_launcher_monochrome.png")
            
        except Exception as e:
            print(f"   ❌ 生成失败: {e}")
            return False
    
    return True

def main():
    print("🎨 Android 应用图标生成器")
    print("=" * 50)
    print()
    
    # 检查是否提供了源图片路径
    if len(sys.argv) > 1:
        source_path = sys.argv[1]
    else:
        source_path = "source_icon.png"
    
    # 检查源图片是否存在
    if not os.path.exists(source_path):
        print(f"❌ 错误: 找不到源图片 '{source_path}'")
        print()
        print("使用方法:")
        print(f"  {sys.argv[0]} <图片路径>")
        print()
        print("或者将图片保存为 'source_icon.png' 在当前目录")
        sys.exit(1)
    
    # 输出目录
    output_base_dir = "app/src/main/res"
    
    # 生成图标
    success = generate_icon(source_path, output_base_dir)
    
    if success:
        print("\n" + "=" * 50)
        print("✅ 所有图标已成功生成！")
        print()
        print("📍 图标位置:")
        for density in ICON_SIZES.keys():
            print(f"   - {output_base_dir}/mipmap-{density}/")
        print()
        print("💡 提示: 请重新构建应用以查看新图标")
    else:
        print("\n❌ 图标生成失败")
        sys.exit(1)

if __name__ == "__main__":
    main()

