#!/usr/bin/env python3
"""
根据游戏主界面横屏截图量到的按钮圆心，反解右锚按钮的“右侧内缩”值（rightInset），
用于填 DeviceHudProfile.kt 的 MEASURED 表。

原理：右锚矩形 left = 帧宽 − rightInset×ratio − 参考宽×s
     按钮圆心 x = left + 参考X×s
  => rightInset = (帧宽 − (3040 − 参考X)×s − 实测圆心X) / ratio

用法：
    python3 measure_right_inset.py --frame 2760 --s 0.724 --attack 2213 --jump 2416 --sprint 2419 --skill 1996
"""
import argparse

REF_WIDTH = 3040
REF_X = {
    "attack": 2517,
    "jump": 2818,
    "sprint": 2823,
    "skill": 2236,
}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--frame", type=float, required=True, help="帧宽，例如 2760")
    ap.add_argument("--s", type=float, required=True, help="标定出的 s，日志里的 HUD 标定 s=")
    ap.add_argument("--ratio", type=float, default=1.0, help="截图宽 ÷ 标定帧宽，同分辨率填 1")
    for name in REF_X:
        ap.add_argument("--" + name, type=float, default=None, help=f"{name} 按钮实测圆心 X")
    args = ap.parse_args()

    values = []
    print(f"参考画布宽 {REF_WIDTH}, s={args.s}, 帧宽={args.frame}, ratio={args.ratio}\n")
    for name, ref_x in REF_X.items():
        measured = getattr(args, name)
        if measured is None:
            continue
        inset = (args.frame - (REF_WIDTH - ref_x) * args.s - measured) / args.ratio
        values.append(inset)
        print(f"{name:7s} 参考X={ref_x:5d} 实测X={measured:7.1f} -> rightInset = {inset:7.2f}")

    if not values:
        print("没有给出任何按钮的实测圆心，无法计算。")
        return

    avg = sum(values) / len(values)
    spread = max(values) - min(values)
    print(f"\n平均 rightInset = {avg:.1f}   离散度 = {spread:.1f} px")
    if spread > 30:
        print("⚠ 离散度偏大：检查按钮是否量错、或这台机 UI 不是统一缩放。")
    print(f"\n填进 DeviceHudProfile.kt：\n"
          f'    Entry(width = {int(args.frame)}, height = <帧高>, buttonRightInset = {avg:.1f}),')


if __name__ == "__main__":
    main()