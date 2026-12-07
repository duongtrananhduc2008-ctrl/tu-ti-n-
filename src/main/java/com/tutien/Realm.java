package com.tutien;

public enum Realm {
    LUYEN_THE("Luyện Thể Cảnh"),
    LUYEN_KHI("Luyện Khí Cảnh"),
    TRUC_CO("Trúc Cơ Cảnh"),
    KHAI_MACH("Khai Mạch Cảnh"),
    NGUNG_KHI("Ngưng Khí Cảnh"),
    KIM_DAN("Kim Đan Cảnh"),
    NGUYEN_ANH("Nguyên Anh Cảnh"),
    HOA_THAN("Hóa Thần Cảnh"),
    LUYEN_HU("Luyện Hư Cảnh"),
    HOP_THE("Hợp Thể Cảnh"),
    DAI_THUA("Đại Thừa Cảnh"),
    DO_KIEP("Độ Kiếp Cảnh"),
    CHAN_TIEN("Chân Tiên Cảnh"),
    KIM_TIEN("Kim Tiên Cảnh"),
    TIEN_QUAN("Tiên Quân Cảnh"),
    TIEN_VUONG("Tiên Vương Cảnh"),
    TIEN_HOANG("Tiên Hoàng Cảnh"),
    TIEN_DE("Tiên Đế Cảnh"),
    DAO_TO("Đạo Tổ Cảnh"),
    HON_DON("Hỗn Độn Chí Tôn Cảnh");

    public static final String[] STAGES = {"Sơ kỳ", "Trung kỳ", "Hậu kỳ", "Đại viên mãn"};
    /** Chỉ số (0-based) của cảnh giới tối thiểu để vào Thượng Giới / Tiên Giới */
    public static final int THUONG_GIOI_MIN = KHAI_MACH.ordinal();
    public static final int TIEN_GIOI_MIN = CHAN_TIEN.ordinal();

    private final String display;
    Realm(String display) { this.display = display; }
    public String display() { return display; }

    public static Realm of(int i) {
        Realm[] v = values();
        return v[Math.max(0, Math.min(v.length - 1, i))];
    }
}
