import { render, screen, fireEvent } from "@testing-library/react";
import { describe, it, expect, vi } from "vitest";
import HerbCard from "../../components/HerbCard";

const mockHerb = {
  id: 1,
  name: "Nhân sâm",
  scientificName: "Panax ginseng",
  family: "Araliaceae",
  description: "Dược liệu quý giúp bổ khí, tăng cường sức khỏe.",
  imageUrl: "https://example.com/nhan-sam.jpg",
};

describe("HerbCard", () => {
  it("hiển thị tên dược liệu", () => {
    render(<HerbCard herb={mockHerb} onClick={() => {}} />);
    expect(screen.getByText("Nhân sâm")).toBeInTheDocument();
  });

  it("hiển thị tên khoa học", () => {
    render(<HerbCard herb={mockHerb} onClick={() => {}} />);
    expect(screen.getByText("Panax ginseng")).toBeInTheDocument();
  });

  it("hiển thị họ dược liệu", () => {
    render(<HerbCard herb={mockHerb} onClick={() => {}} />);
    expect(screen.getByText("Araliaceae")).toBeInTheDocument();
  });

  it("hiển thị mô tả", () => {
    render(<HerbCard herb={mockHerb} onClick={() => {}} />);
    expect(screen.getByText(mockHerb.description)).toBeInTheDocument();
  });

  it("hiển thị ảnh thumbnail khi có imageUrl", () => {
    render(<HerbCard herb={mockHerb} onClick={() => {}} />);
    const img = screen.getByAltText("Nhân sâm");
    expect(img).toBeInTheDocument();
    expect(img).toHaveAttribute("src", mockHerb.imageUrl);
  });

  it("hiển thị icon lá khi không có imageUrl", () => {
    const herbNoImage = { ...mockHerb, imageUrl: null };
    const { container } = render(
      <HerbCard herb={herbNoImage} onClick={() => {}} />,
    );
    // Khi không có ảnh, hiện gradient + icon
    expect(screen.queryByRole("img")).not.toBeInTheDocument();
    expect(container.querySelector(".bg-gradient-to-br")).toBeInTheDocument();
  });

  it("hiển thị fallback khi ảnh load lỗi", () => {
    const { container } = render(
      <HerbCard herb={mockHerb} onClick={() => {}} />,
    );
    const img = screen.getByAltText("Nhân sâm");

    // Simulate lỗi load ảnh
    fireEvent.error(img);

    // Sau khi lỗi -> hiển thị gradient fallback
    expect(container.querySelector(".bg-gradient-to-br")).toBeInTheDocument();
  });

  it("gọi onClick khi click vào card", () => {
    const handleClick = vi.fn();
    render(<HerbCard herb={mockHerb} onClick={handleClick} />);

    fireEvent.click(screen.getByText("Nhân sâm"));
    expect(handleClick).toHaveBeenCalledTimes(1);
  });

  it("không hiển thị tên khoa học khi không có", () => {
    const herbNoScientific = { ...mockHerb, scientificName: null };
    render(<HerbCard herb={herbNoScientific} onClick={() => {}} />);
    expect(screen.queryByText("Panax ginseng")).not.toBeInTheDocument();
  });
});
