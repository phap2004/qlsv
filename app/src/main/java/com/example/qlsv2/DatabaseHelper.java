package com.example.qlsv2;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;


import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "qlsv.db";
    private static final int    DB_VERSION = 19;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL, " +
                "role TEXT NOT NULL, " +
                "masv TEXT, " +
                "magv TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS khoa (" +
                "makhoa TEXT PRIMARY KEY, " +
                "tenkhoa TEXT NOT NULL)");

        db.execSQL("CREATE TABLE IF NOT EXISTS lop (" +
                "malop TEXT PRIMARY KEY, " +
                "tenlop TEXT NOT NULL, " +
                "makhoa TEXT NOT NULL, " +
                "FOREIGN KEY (makhoa) REFERENCES khoa(makhoa))");

        db.execSQL("CREATE TABLE IF NOT EXISTS sinhvien (" +
                "masv TEXT PRIMARY KEY, " +
                "hoten TEXT NOT NULL, " +
                "ngaysinh TEXT, " +
                "cccd TEXT, " +
                "malop TEXT, " +
                "FOREIGN KEY(malop) REFERENCES lop(malop))");

        db.execSQL("CREATE TABLE IF NOT EXISTS giaovien (" +
                "magv TEXT PRIMARY KEY, " +
                "hoten TEXT NOT NULL, " +
                "email TEXT, " +
                "cccd TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS monhoc (" +
                "mamon TEXT PRIMARY KEY, " +
                "tenmon TEXT NOT NULL, " +
                "tinchi INTEGER)");

        db.execSQL("CREATE TABLE IF NOT EXISTS phancong (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "magv TEXT NOT NULL, " +
                "mamon TEXT NOT NULL, " +
                "hocky TEXT, " +
                "namhoc TEXT, " +
                "FOREIGN KEY (magv) REFERENCES giaovien(magv), " +
                "FOREIGN KEY (mamon) REFERENCES monhoc(mamon))");

        db.execSQL("CREATE TABLE IF NOT EXISTS dangkymon (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "masv TEXT NOT NULL, " +
                "mamon TEXT NOT NULL, " +
                "hocky TEXT, " +
                "namhoc TEXT, " +
                "idphancong INTEGER NOT NULL, " +
                "trangthai TEXT CHECK(trangthai IN ('1', '0')) NOT NULL, " +
                "diem REAL, " +
                "FOREIGN KEY (masv) REFERENCES sinhvien(masv), " +
                "FOREIGN KEY (mamon) REFERENCES monhoc(mamon), " +
                "FOREIGN KEY (idphancong) REFERENCES phancong(id))");

        //dl mau
        db.execSQL("INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin')");

        db.execSQL("INSERT INTO khoa VALUES ('CNTT', 'Công nghệ thông tin')");
        db.execSQL("INSERT INTO khoa VALUES ('QTKD', 'Quản trị kinh doanh')");
        db.execSQL("INSERT INTO khoa VALUES ('NN', 'Ngoại ngữ')");

        db.execSQL("INSERT INTO lop VALUES ('CNTT1', 'Khoa hoc máy tính', 'CNTT')");
        db.execSQL("INSERT INTO lop VALUES ('CNTT2', 'Trí tuệ nhân tạo', 'CNTT')");

        db.execSQL("INSERT INTO lop VALUES ('KD', 'Quản trị kinh doanh', 'QTKD')");
        db.execSQL("INSERT INTO lop VALUES ('MKT', 'Marketing', 'QTKD')");

        db.execSQL("INSERT INTO lop VALUES ('NNA', 'Ngôn ngữ Anh', 'NN')");
        db.execSQL("INSERT INTO lop VALUES ('NNT', 'Ngôn ngữ Trung', 'NN')");

        /*
        // Khoa
        db.execSQL("INSERT INTO khoa (makhoa, tenkhoa) VALUES " +
                "('CNTT', 'Công nghệ thông tin')," +
                "('QTKD', 'Quản trị kinh doanh')");

        // Lớp
        db.execSQL("INSERT INTO lop (malop, tenlop, makhoa) VALUES " +
                "('CTK44', 'Công nghệ thông tin 44', 'CNTT')," +
                "('QK42', 'Quản trị kinh doanh 42', 'QTKD')");

        // Sinh viên
        db.execSQL("INSERT INTO sinhvien (masv, hoten, ngaysinh, cccd, malop) VALUES " +
                "('SV001', 'Nguyễn Văn A', '2002-05-14', '123456789012', 'CTK44')," +
                "('SV002', 'Trần Thị B', '2001-10-22', '987654321098', 'QK42')");

        // Giảng viên
        db.execSQL("INSERT INTO giaovien (magv, hoten, email, cccd) VALUES " +
                "('GV001', 'Lê Văn C', 'levanc@example.com', '555555555555')," +
                "('GV002', 'Phạm Thị D', 'phamthid@example.com', '666666666666')");

        // Users
        db.execSQL("INSERT INTO users (username, password, role, masv, magv) VALUES " +
                "('sv1', '123', 'student', 'SV001', NULL)," +
                "('sv2', '123', 'student', 'SV002', NULL)," +
                "('gv1', '123', 'teacher', NULL, 'GV001')," +
                "('admin', 'admin', 'admin', NULL, NULL)");

        // Môn học
        db.execSQL("INSERT INTO monhoc (mamon, tenmon, tinchi) VALUES " +
                "('MH001', 'Lập trình Java', 3)," +
                "('MH002', 'Cơ sở dữ liệu', 3)," +
                "('MH003', 'Kinh tế vi mô', 2)");

        // Phân công
        db.execSQL("INSERT INTO phancong (id, magv, mamon, hocky, namhoc) VALUES " +
                "(1, 'GV001', 'MH001', 'HK1', '2024-2025')," +
                "(2, 'GV001', 'MH002', 'HK1', '2024-2025')," +
                "(3, 'GV002', 'MH003', 'HK2', '2024-2025')");

        // Đăng ký môn học
        db.execSQL("INSERT INTO dangkymon (masv, mamon, hocky, namhoc, idphancong, trangthai, diem) VALUES " +
                "('SV001', 'MH001', 'HK1', '2024-2025', 1, '1', 7.5)," +
                "('SV001', 'MH002', 'HK1', '2024-2025', 2, '1', 8.0)," +
                "('SV001', 'MH003', 'HK2', '2024-2025', 3, '1', 6.5)," +
                "('SV002', 'MH001', 'HK1', '2024-2025', 1, '1', 5.0)");
        */

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS dangkymon");
        db.execSQL("DROP TABLE IF EXISTS phancong");
        db.execSQL("DROP TABLE IF EXISTS monhoc");
        db.execSQL("DROP TABLE IF EXISTS giaovien");
        db.execSQL("DROP TABLE IF EXISTS sinhvien");
        db.execSQL("DROP TABLE IF EXISTS lop");
        db.execSQL("DROP TABLE IF EXISTS khoa");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }


   //user
    public String checkLogin(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT role FROM users WHERE username = ? AND password = ?",
                new String[]{username, password});
        String role = null;
        if (cursor.moveToFirst()) role = cursor.getString(0);
        cursor.close();
        return role;
    }
    //them user
    public boolean insertUser(String username, String password, String role, String masv, String magv) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        values.put("role", role);
        values.put("masv", masv);
        values.put("magv", magv);
        return db.insert("users", null, values) != -1;
    }

    //doi mk
    public boolean updateUserPassword(String username, String newPassword) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("password", newPassword);
        return db.update("users", v, "username = ?", new String[]{username}) > 0;
    }


    //them sv
    public boolean insertSinhVien(String masv, String hoten, String ngaysinh,
                                  String malop, String cccd) {
        ContentValues v = new ContentValues();
        v.put("masv", masv);
        v.put("hoten", hoten);
        v.put("ngaysinh", ngaysinh);
        v.put("malop", malop);
        v.put("cccd", cccd);
        return getWritableDatabase().insert("sinhvien", null, v) != -1;
    }

    //sua sv
    public boolean updateSinhVien(String masv, String hoten,
                                  String ngaysinh, String malop, String cccd) {
        ContentValues v = new ContentValues();
        v.put("hoten", hoten);
        v.put("ngaysinh", ngaysinh);
        v.put("malop", malop);
        v.put("cccd", cccd);
        return getWritableDatabase()
                .update("sinhvien", v, "masv = ?", new String[]{masv}) > 0;
    }

    //xoa sv
    public boolean deleteSinhVien(String masv) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            // 1. Xoá các đăng ký môn của SV
            db.delete("dangkymon", "masv = ?", new String[]{masv});

            // 2. Xoá tài khoản user của SV
            db.delete("users", "masv = ?", new String[]{masv});

            // 3. Xoá sinh viên
            int rows = db.delete("sinhvien", "masv = ?", new String[]{masv});

            db.setTransactionSuccessful();
            return rows > 0;               // true nếu xoá được >=1 dòng
        } finally {
            db.endTransaction();
        }
    }


    //kt ma sv
    public boolean checkmasv(String masv) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM sinhvien WHERE masv = ?", new String[]{masv});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    // lay ds sv
    public List<SinhVien> getAllSinhVien() {
        List<SinhVien> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT masv, hoten, ngaysinh, cccd, malop FROM sinhvien", null);
        while (c.moveToNext()) {
            list.add(new SinhVien(
                    c.getString(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4)));
        }
        c.close();
        return list;
    }

    //tu tang masv
    public String getNextMaSV() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT IFNULL(MAX(CAST(SUBSTR(masv, 3) AS INTEGER)), 0) + 1 FROM sinhvien",
                null);
        int next = 1;
        if (c.moveToFirst()) next = c.getInt(0);
        c.close();
        return String.format(Locale.getDefault(), "SV%03d", next);
    }

    // lay thong tin sv dua vao masv
    public Cursor getUserByMaSV(String masv) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM sinhvien WHERE masv = ?", new String[]{masv});
    }

    //lay tensv dua vao masv
    public String getTenSinhVienByMa(String masv) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT hoten FROM sinhvien WHERE masv = ?", new String[]{masv});
        String ten = "";
        if (c.moveToFirst()) ten = c.getString(0);
        c.close();
        return ten;
    }


    //them gv
    public boolean insertGiaoVien(String magv, String hoten,
                                  String email, String cccd) {
        ContentValues v = new ContentValues();
        v.put("magv", magv);
        v.put("hoten", hoten);
        v.put("email", email);
        v.put("cccd", cccd);
        return getWritableDatabase().insert("giaovien", null, v) != -1;
    }
    //sua gv
    public boolean updateGiaoVien(String magv, String hoten,
                                  String email, String cccd) {
        ContentValues v = new ContentValues();
        v.put("hoten", hoten);
        v.put("email", email);
        v.put("cccd", cccd);
        return getWritableDatabase()
                .update("giaovien", v, "magv = ?", new String[]{magv}) > 0;
    }
    //xoa gv
    public boolean deleteGiaoVien(String magv) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            // 1. Xoá đăng ký môn liên quan qua bảng phancong
            db.execSQL(
                    "DELETE FROM dangkymon " +
                            "WHERE idphancong IN (SELECT id FROM phancong WHERE magv = ?)",
                    new Object[]{magv}
            );

            // 2. Xoá phân công giảng dạy
            db.delete("phancong", "magv = ?", new String[]{magv});

            // 3. Xoá tài khoản user của giảng viên
            db.delete("users", "magv = ?", new String[]{magv});

            // 4. Cuối cùng xoá giảng viên
            int rows = db.delete("giaovien", "magv = ?", new String[]{magv});

            db.setTransactionSuccessful();
            return rows > 0;          // true nếu xoá được ít nhất 1 GV
        } finally {
            db.endTransaction();
        }
    }

    //check magv
    public boolean checkmagv(String magv) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM giaovien WHERE magv = ?", new String[]{magv});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }
    //lay danh sach gv
    public List<GiaoVien> getAllGiaoVien() {
        List<GiaoVien> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM giaovien", null);
        while (c.moveToNext()) {
            list.add(new GiaoVien(
                    c.getString(0), c.getString(1),
                    c.getString(2), c.getString(3)));
        }
        c.close();
        return list;
    }
    //lay thong tin gv tu magv
    public Cursor getUserByMaGV(String magv) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM giaovien WHERE magv = ?", new String[]{magv});
    }
    //tu dong tang magv
    public String getNextMaGV() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT IFNULL(MAX(CAST(SUBSTR(magv, 3) AS INTEGER)), 0) + 1 FROM giaovien",
                null);
        int next = 1;
        if (c.moveToFirst()) next = c.getInt(0);
        c.close();
        return String.format(Locale.getDefault(), "GV%03d", next);
    }

   //Mon hoc
    //them mon hoc
    public boolean themMonHoc(String mamon, String tenmon, int tinchi) {
        ContentValues v = new ContentValues();
        v.put("mamon", mamon);
        v.put("tenmon", tenmon);
        v.put("tinchi", tinchi);
        return getWritableDatabase().insert("monhoc", null, v) != -1;
    }
    //cap nhat mon hoc
    public boolean capNhatMonHoc(String mamon, String tenmon, int tinchi) {
        ContentValues v = new ContentValues();
        v.put("tenmon", tenmon);
        v.put("tinchi", tinchi);
        return getWritableDatabase()
                .update("monhoc", v, "mamon = ?", new String[]{mamon}) > 0;
    }
    //xoa mon hoc
    public boolean xoaMonHoc(String mamon) {
        return getWritableDatabase()
                .delete("monhoc", "mamon = ?", new String[]{mamon}) > 0;
    }
    //lay danh sach mon hoc
    public List<MonHoc> getAllMonHoc() {
        List<MonHoc> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT mamon, tenmon, tinchi FROM monhoc", null);
        while (c.moveToNext()) {
            list.add(new MonHoc(c.getString(0), c.getString(1), c.getInt(2)));
        }
        c.close();
        return list;
    }
    //tim mon hoc
    public List<String> timMonHoc(String keyword) {
        List<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT mamon, tenmon, tinchi FROM monhoc WHERE tenmon LIKE ?",
                new String[]{"%" + keyword + "%"});
        while (c.moveToNext()) {
            list.add(c.getString(0) + " - " + c.getString(1) + " - " + c.getInt(2) + " tín chỉ");
        }
        c.close();
        return list;
    }
    //lay ma mon hoc
    public List<String> getMamon() {
        List<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT mamon, tenmon FROM monhoc", null);
        while (c.moveToNext()) list.add(c.getString(0) + " - " + c.getString(1));
        c.close();
        return list;
    }

    //ma mon hoc tu tang
    public String getNextMaMon() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT IFNULL(MAX(CAST(SUBSTR(mamon, 3) AS INTEGER)), 0) + 1 FROM monhoc",
                null);
        int next = 1;
        if (c.moveToFirst()) next = c.getInt(0);
        c.close();
        return String.format("MH%03d", next);
    }

    //Phan cong
    //them phan cong
    public boolean insertPhanCong(String magv, String mamon,
                                  String hocky, String namhoc) {
        ContentValues v = new ContentValues();
        v.put("magv", magv);
        v.put("mamon", mamon);
        v.put("hocky", hocky);
        v.put("namhoc", namhoc);
        return getWritableDatabase().insert("phancong", null, v) != -1;
    }
    //sua phan cong
    public boolean updatePhanCong(int id, String magv, String mamon,
                                  String hocky, String namhoc) {
        ContentValues v = new ContentValues();
        v.put("magv", magv);
        v.put("mamon", mamon);
        v.put("hocky", hocky);
        v.put("namhoc", namhoc);
        return getWritableDatabase()
                .update("phancong", v, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }
    //xoa phan cong
    public boolean deletePhanCong(int idPhanCong) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            // 1. Xoá bảng con dangkymon trước
            db.delete("dangkymon", "idphancong = ?", new String[]{String.valueOf(idPhanCong)});

            // 2. Xoá chính bản ghi phancong
            int rows = db.delete("phancong", "id = ?", new String[]{String.valueOf(idPhanCong)});

            db.setTransactionSuccessful();
            return rows > 0;  // trả về true nếu xoá được ít nhất 1 dòng
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction();
        }
    }

    //lay danh sach phan cong
    public List<String> getAllPhanCong() {
        List<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, magv, mamon, hocky, namhoc FROM phancong", null);
        while (c.moveToNext()) {
            list.add(c.getInt(0) + " - GV: " + c.getString(1) +
                    " | Môn: " + c.getString(2) +
                    " | Học kỳ: " + c.getString(3) +
                    " | Năm: " + c.getString(4));
        }
        c.close();
        return list;
    }
    //lay danh sach phan cong cua 1 giao vien dua vao magv
    public ArrayList<PhanCong> getPhanCongByMagv(String magv) {
        ArrayList<PhanCong> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT p.id, p.magv, p.mamon, m.tenmon, p.hocky, p.namhoc " +
                        "FROM phancong p JOIN monhoc m ON p.mamon = m.mamon " +
                        "WHERE p.magv = ?",
                new String[]{magv});
        while (c.moveToNext()) {
            list.add(new PhanCong(c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4), c.getString(5)));
        }
        c.close();
        return list;
    }
    //lay danh sach sv da dk mon hoc
    public ArrayList<String> getSinhVienByPhanCong(int idPhanCong) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<String> list = new ArrayList<>();

        Cursor c = db.rawQuery(
                "SELECT sv.masv, sv.hoten, dk.diem " +
                        "FROM dangkymon dk JOIN sinhvien sv ON dk.masv = sv.masv " +
                        "WHERE dk.idphancong = ?", new String[]{String.valueOf(idPhanCong)});

        while (c.moveToNext()) {
            String masv  = c.getString(0);
            String hoten = c.getString(1);
            Float  diem  = c.isNull(2) ? null : c.getFloat(2);

            list.add(masv + " - " + hoten + (diem == null ? "" : (" - " + diem)));
        }
        c.close();
        return list;
    }
    //cap nhat diem
    public boolean capNhatDiem(int idPhanCong, String masv, float diem) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("diem", diem);

        int rows = db.update(
                "dangkymon",
                cv,
                "idphancong = ? AND masv = ?",
                new String[]{String.valueOf(idPhanCong), masv});

        return rows > 0;
    }

    //mon hoc da duoc phan cong
    public boolean monDaCoGV(String mamon, String hocky, String namhoc) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM phancong WHERE mamon = ? AND hocky = ? AND namhoc = ?",
                new String[]{mamon, hocky, namhoc});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }
    //kiem tra phan cong co ton tai khong?(ma nay da co ng day o ky nay)
    public boolean isSameRecord(int id, String mamon, String hocky, String namhoc) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM phancong WHERE id = ? AND mamon = ? AND hocky = ? AND namhoc = ?",
                new String[]{String.valueOf(id), mamon, hocky, namhoc});
        boolean same = c.moveToFirst();
        c.close();
        return same;
    }
    //lay magv
    public List<String> getMagv() {
        List<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT magv, hoten FROM giaovien", null);
        while (c.moveToNext()) list.add(c.getString(0) + " - " + c.getString(1));
        c.close();
        return list;
    }

    //dem so sv
    public int demSinhVien() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM sinhvien", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }
    //dem so gv
    public int demGiaoVien() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM giaovien", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }
    //dem so user
    public int demUser() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM users", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }
    //dem so mon hoc
    public int demMonhoc() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(DISTINCT mamon) FROM monhoc", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }
    //dem sv da dang ky mon hoc
    public int demSinhVienDaDangKyMon() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(DISTINCT masv) FROM dangkymon", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }
    //tinh GPA
    public double tinhGPA(String masv) {
        double tong = 0;
        int tongTC = 0;
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT d.diem, m.tinchi " +
                        "FROM dangkymon d JOIN monhoc m ON d.mamon = m.mamon " +
                        "WHERE d.masv = ? AND d.trangthai = '1' AND d.diem IS NOT NULL",
                new String[]{masv});
        while (c.moveToNext()) {
            tong += c.getDouble(0) * c.getInt(1);
            tongTC += c.getInt(1);
        }
        c.close();
        return tongTC == 0 ? 0 : tong / tongTC;
    }
    //lay danh sach ma lop
    public List<String> getAllMaLop() {
        List<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT malop FROM lop", null);
        while (c.moveToNext()) list.add(c.getString(0));
        c.close();
        return list;
    }
    //doi mat khau sv & gv
    public boolean doiMatKhau(String username, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("password", newPassword);
        int rows = db.update("users", values, "username = ?", new String[]{username});
        return rows > 0;
    }
    //dat lai mk cho gv
    public boolean datLaiMatKhauGV(String magv) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT cccd FROM giaovien WHERE magv = ?", new String[]{magv});
        if (cursor.moveToFirst()) {
            String cccd = cursor.getString(0);

            // Cập nhật mật khẩu trong bảng users (username = magv)
            ContentValues values = new ContentValues();
            values.put("password", cccd); // mật khẩu mới = cccd

            int rows = db.update("users", values, "username = ?", new String[]{magv});
            cursor.close();
            return rows > 0;
        }
        cursor.close();
        return false;
    }
    //dat lai mk cho sv
    public boolean datLaiMatKhauSV(String masv) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT cccd FROM sinhvien WHERE masv = ?", new String[]{masv});
        if (cursor.moveToFirst()) {
            String newPassword = cursor.getString(0);
            cursor.close();

            ContentValues values = new ContentValues();
            values.put("password", newPassword);
            int result = db.update("users", values, "username = ?", new String[]{masv});
            return result > 0;
        } else {
            cursor.close();
            return false;
        }
    }

    // lay thong tin sv dua vao ma sv (trar ve doi tuong SinhVien)
    public SinhVien getThongTinSinhVien(String masv) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT masv, hoten, ngaysinh, cccd, malop " +
                        "FROM sinhvien " +
                        "WHERE masv = ?",
                new String[]{ masv });

        SinhVien sv = null;
        if (c.moveToFirst()) {
            sv = new SinhVien(
                    c.getString(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4));
        }
        c.close();
        return sv;    // null nếu không tìm thấy
    }
    //lay ten khoa theo ma lop
    public String getTenKhoaTheoMaLop(String maLop) {
        SQLiteDatabase db = this.getReadableDatabase();
        String tenKhoa = "";

        Cursor cursor = db.rawQuery(
                "SELECT tenkhoa FROM khoa " +
                        "JOIN lop ON khoa.makhoa = lop.makhoa " +
                        "WHERE lop.malop = ?",
                new String[]{maLop}
        );

        if (cursor.moveToFirst()) {
            tenKhoa = cursor.getString(0);
        }
        cursor.close();
        return tenKhoa;
    }

    public GiaoVien getThongTinGiaoVien(String maGv) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT magv, hoten, email, cccd FROM giaovien WHERE magv = ?",
                new String[]{maGv}
        );

        if (cursor.moveToFirst()) {
            String magv = cursor.getString(0);
            String hoten = cursor.getString(1);
            String email = cursor.getString(2);
            String cccd = cursor.getString(3);
            cursor.close();
            return new GiaoVien(magv, hoten, email, cccd);
        }

        cursor.close();
        return null;
    }
    //tra ve list hoc ky
    public List<String> getDistinctHocKy() {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DISTINCT hocky FROM phancong", null);
        while (cursor.moveToNext()) {
            list.add(cursor.getString(0));
        }
        cursor.close();
        return list;
    }
    //tra ve list nam hoc
    public List<String> getDistinctNamHoc() {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DISTINCT namhoc FROM phancong", null);
        while (cursor.moveToNext()) {
            list.add(cursor.getString(0));
        }
        cursor.close();
        return list;
    }

    //lay list ten mon hoc chua dang ky
    public List<String> getTenMonHocChuaDangKy(String masv, String hocky, String namhoc) {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT tenmon FROM monhoc WHERE mamon IN (SELECT mamon FROM phancong WHERE hocky=? AND namhoc=?) " +
                        "AND mamon NOT IN (SELECT mamon FROM dangkymon WHERE masv=? AND hocky=? AND namhoc=? AND trangthai='1')",
                new String[]{hocky, namhoc, masv, hocky, namhoc});
        while (c.moveToNext()) list.add(c.getString(0));
        c.close();
        return list;
    }
    //lay list ten mon hoc da dang ky
    public List<String> getTenMonDaDangKy(String masv, String hocky, String namhoc) {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT mh.tenmon FROM monhoc mh JOIN dangkymon dk ON mh.mamon = dk.mamon " +
                        "WHERE dk.masv=? AND dk.hocky=? AND dk.namhoc=? AND dk.trangthai='1'",
                new String[]{masv, hocky, namhoc});
        while (c.moveToNext()) list.add(c.getString(0));
        c.close();
        return list;
    }

    //lay ma mon dua vao ten
    public String getMaMonTuTen(String tenMon) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT mamon FROM monhoc WHERE tenmon=?", new String[]{tenMon});
        String mamon = null;
        if (c.moveToFirst()) mamon = c.getString(0);
        c.close();
        return mamon;
    }

    //dang ky mon
    public boolean dangKyMon(String masv, String mamon, String hocky, String namhoc) {
        SQLiteDatabase db = getWritableDatabase();

        // Tìm lớp học phần phù hợp
        Cursor cPC = db.rawQuery("SELECT id FROM phancong WHERE mamon=? AND hocky=? AND namhoc=? LIMIT 1",
                new String[]{mamon, hocky, namhoc});
        if (!cPC.moveToFirst()) {
            cPC.close();
            return false; // Không tồn tại lớp học phần
        }
        int idPC = cPC.getInt(0);
        cPC.close();

        // Kiểm tra sinh viên đã đăng ký chưa
        Cursor cExist = db.rawQuery("SELECT 1 FROM dangkymon WHERE masv=? AND mamon=? AND hocky=? AND namhoc=? AND trangthai='1'",
                new String[]{masv, mamon, hocky, namhoc});
        boolean exist = cExist.moveToFirst();
        cExist.close();
        if (exist) return false; // Đã đăng ký

        ContentValues v = new ContentValues();
        v.put("masv", masv);
        v.put("mamon", mamon);
        v.put("hocky", hocky);
        v.put("namhoc", namhoc);
        v.put("idphancong", idPC);
        v.put("trangthai", "1");
        v.putNull("diem");

        return db.insert("dangkymon", null, v) != -1;
    }

    //huy dang ky mon
    public boolean huyDangKyMon(String masv, String mamon, String hocky, String namhoc) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("trangthai", "0");
        int rows = db.update("dangkymon", v, "masv=? AND mamon=? AND hocky=? AND namhoc=? AND trangthai='1'",
                new String[]{masv, mamon, hocky, namhoc});
        return rows > 0;
    }
    //kt cccd cua sv co ton tai khong
    public boolean isCccdExistsSinhVien(String cccd, @Nullable String exceptMasv) {
        String sql = "SELECT 1 FROM sinhvien WHERE cccd = ?" +
                (exceptMasv != null && !exceptMasv.isEmpty() ? " AND masv != ?" : "") +
                " LIMIT 1";
        String[] args = (exceptMasv != null && !exceptMasv.isEmpty())
                ? new String[]{cccd, exceptMasv}
                : new String[]{cccd};
        Cursor cur = getReadableDatabase().rawQuery(sql, args);
        boolean exists = cur.moveToFirst();
        cur.close();
        return exists;
    }
    //kt cccd cua gv co ton tai khong
    public boolean isCccdExistsGiaoVien(String cccd, @Nullable String exceptMagv) {
        String sql = "SELECT 1 FROM giaovien WHERE cccd = ?" +
                (exceptMagv != null && !exceptMagv.isEmpty() ? " AND magv != ?" : "") +
                " LIMIT 1";
        String[] args = (exceptMagv != null && !exceptMagv.isEmpty())
                ? new String[]{cccd, exceptMagv}
                : new String[]{cccd};
        Cursor cur = getReadableDatabase().rawQuery(sql, args);
        boolean exists = cur.moveToFirst();
        cur.close();
        return exists;
    }

    //lấy ds bảng điểm
    public ArrayList<String> getBangDiemChiTiet(String masv, String hk, String nh) {
        ArrayList<String> list = new ArrayList<>();
        String sql =
                "SELECT mh.tenmon, dk.diem " +
                        "FROM dangkymon dk JOIN monhoc mh ON dk.mamon = mh.mamon " +
                        "WHERE dk.masv = ? AND dk.trangthai = '1' " +
                        "  AND dk.hocky = ? AND dk.namhoc = ?";
        Cursor c = getReadableDatabase().rawQuery(sql, new String[]{masv, hk, nh});
        while (c.moveToNext()) {
            String ten = c.getString(0);
            double d  = c.getDouble(1);
            list.add(ten + " - " + d);
        }
        c.close();
        return list;
    }

    //GPA
    public double tinhGPA(String masv, String hk, String nh) {
        String sql =
                "SELECT AVG(diem) FROM dangkymon " +
                        "WHERE masv = ? AND trangthai = '1' " +
                        "  AND hocky = ? AND namhoc = ?";
        Cursor c = getReadableDatabase().rawQuery(sql, new String[]{masv, hk, nh});
        double gpa = 0;
        if (c.moveToFirst()) gpa = c.getDouble(0);
        c.close();
        return gpa;
    }

    public double tinhGPATheoNam(String masv, String namHoc) {
        String sql = "SELECT AVG(diem) FROM dangkymon " +
                "WHERE masv = ? AND trangthai = '1' AND namhoc = ?";
        Cursor c = getReadableDatabase().rawQuery(sql, new String[]{masv, namHoc});
        double gpa = 0;
        if (c.moveToFirst()) gpa = c.getDouble(0);
        c.close();
        return gpa;
    }

    // lay hoten sv dua vao username
    public String getHoTenSVbyUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hoten = null;

        String sql = "SELECT sv.hoten " +
                "FROM users u JOIN sinhvien sv ON u.masv = sv.masv " +
                "WHERE u.username = ? LIMIT 1";

        Cursor c = db.rawQuery(sql, new String[]{username});
        if (c.moveToFirst()) {
            hoten = c.getString(0);
        }
        c.close();
        db.close();

        return hoten != null ? hoten : "bạn";
    }
    // Trong lớp DatabaseHelper
    public String getHoTenGVbyUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hoten = null;

        String sql = "SELECT gv.hoten " +
                "FROM users u JOIN giaovien gv ON u.magv = gv.magv " +
                "WHERE u.username = ? LIMIT 1";

        Cursor c = db.rawQuery(sql, new String[]{username});
        if (c.moveToFirst()) {
            hoten = c.getString(0);
        }
        c.close();
        db.close();

        return hoten != null ? hoten : "thầy/cô";
    }

}
