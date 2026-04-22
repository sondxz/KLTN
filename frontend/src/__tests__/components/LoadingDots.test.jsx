import { render, screen } from "@testing-library/react";
import { describe, it, expect } from "vitest";
import LoadingDots from "../../components/LoadingDots";

describe("LoadingDots", () => {
  it("render 3 dấu chấm loading", () => {
    const { container } = render(<LoadingDots />);
    const dots = container.querySelectorAll(".loading-dot");
    expect(dots).toHaveLength(3);
  });

  it("mỗi dấu chấm có class rounded-full", () => {
    const { container } = render(<LoadingDots />);
    const dots = container.querySelectorAll(".loading-dot");
    dots.forEach((dot) => {
      expect(dot).toHaveClass("rounded-full");
    });
  });
});
