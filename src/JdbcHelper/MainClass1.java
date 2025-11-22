
package JdbcHelper;
import DAO.*;
import java.sql.Connection;
import java.sql.SQLException;
public class MainClass1 {
     public static void main(String[] args) {
        try (Connection conn = JdbcHelper.getConnection()) { // Mở 1 kết nối duy nhất
            System.out.println("Kết nối cơ sở dữ liệu thành công!");

            // Khởi tạo các DAO với cùng một kết nối
            NhanSuDAO nhanSuDAO = new NhanSuDAO(conn);
            PhongBanDAO phongBanDAO = new PhongBanDAO();
            ChamCongDAO chamCongDAO = new ChamCongDAO(conn);
            DaoTaoDAO daoTaoDAO = new DaoTaoDAO(conn);
            TuyenDungDAO tuyenDungDAO = new TuyenDungDAO(conn);
            BaoHiemDAO baoHiemDAO = new BaoHiemDAO(conn);
            HopDongDAO hopDongDAO = new HopDongDAO(conn);
            TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO(conn);

            System.out.println("Các DAO đã được khởi tạo thành công!");

        } catch (SQLException e) {
            System.out.println("Kết nối thất bại!");
            e.printStackTrace(); // Hiển thị lỗi chi tiết
        }
    }
}
