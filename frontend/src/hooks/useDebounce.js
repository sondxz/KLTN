import { useState, useEffect } from "react";

/**
 * Custom hook để debounce một giá trị.
 * Trì hoãn cập nhật giá trị cho đến khi người dùng ngừng thay đổi
 * trong khoảng thời gian delay (ms).
 *
 * @param {any} value - Giá trị cần debounce
 * @param {number} delay - Thời gian trì hoãn (ms), mặc định 300ms
 * @returns {any} Giá trị đã được debounce
 */
export default function useDebounce(value, delay = 300) {
  const [debouncedValue, setDebouncedValue] = useState(value);

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedValue(value);
    }, delay);

    return () => {
      clearTimeout(timer);
    };
  }, [value, delay]);

  return debouncedValue;
}
