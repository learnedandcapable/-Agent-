// 通用工具函数（基于 clsx + tailwind-merge）
import { clsx, type ClassValue } from 'clsx'
import { twMerge } from 'tailwind-merge'

/** className 合并 */
export function cn(...inputs: ClassValue[]): string {
  return twMerge(clsx(inputs))
}
