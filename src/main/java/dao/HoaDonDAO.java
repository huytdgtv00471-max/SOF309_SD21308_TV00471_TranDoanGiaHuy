package dao;

import entity.ChiTietHoaDon;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.Query;
import jakarta.persistence.StoredProcedureQuery;
import util.JPAUtil;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@SuppressWarnings({"SqlResolve", "SqlNoDataSourceInspection"})
public class HoaDonDAO {

    private static final Logger LOGGER = Logger.getLogger(HoaDonDAO.class.getName());

    // =====================================================================
    // XUẤT HÓA ĐƠN HÀNG LOẠT
    // =====================================================================
    public String xuatHoaDonHangLoat(int thang, int nam) {
        if (thang < 1 || thang > 12) {
            return "Tháng phải nằm trong khoảng từ 1 đến 12.";
        }
        if (nam < 2000) {
            return "Năm không hợp lệ.";
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            StoredProcedureQuery sp = em.createStoredProcedureQuery("dbo.sp_XuatHoaDonHangLoat");
            sp.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(2, Integer.class, ParameterMode.IN);
            sp.setParameter(1, thang);
            sp.setParameter(2, nam);
            sp.execute();
            tx.commit();
            return null;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            String msg = extractRootMessage(e);
            LOGGER.log(Level.SEVERE, "xuatHoaDonHangLoat FAILED: " + msg, e);
            return msg;
        } finally {
            em.close();
        }
    }

    // =====================================================================
    // DANH SÁCH HÓA ĐƠN THEO KỲ (điều kiện động, tránh lỗi tham số NULL của SQL Server)
    // =====================================================================
    @SuppressWarnings("unchecked")
    public List<Object[]> findHoaDonTheoKy(Integer thang, Integer nam, String trangThai) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            boolean locTrangThai = trangThai != null
                    && !trangThai.isBlank()
                    && !"ALL".equalsIgnoreCase(trangThai);

            StringBuilder sql = new StringBuilder(
                    "SELECT " +
                            "  h.id AS hoaDonId, " +
                            "  c.soPhong, " +
                            "  cd.hoTen AS tenChuHo, " +
                            "  h.thang, " +
                            "  h.nam, " +
                            "  h.tongTien, " +
                            "  h.trangThaiThanhToan " +
                            "FROM dbo.hoaDon h " +
                            "JOIN dbo.canHo c ON c.id = h.maCanHo " +
                            "LEFT JOIN dbo.cuDan cd ON cd.maCanHo = c.id " +
                            "  AND cd.loaiCuDan = 'ChuHo' AND cd.trangThai = 'DangO' " +
                            "WHERE 1=1 ");

            if (thang != null) sql.append(" AND h.thang = :thang");
            if (nam != null) sql.append(" AND h.nam = :nam");
            if (locTrangThai) sql.append(" AND h.trangThaiThanhToan = :trangThai");
            sql.append(" ORDER BY h.nam DESC, h.thang DESC, c.soPhong ASC");

            Query q = em.createNativeQuery(sql.toString());
            if (thang != null) q.setParameter("thang", thang);
            if (nam != null) q.setParameter("nam", nam);
            if (locTrangThai) q.setParameter("trangThai", trangThai);

            return q.getResultList();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "findHoaDonTheoKy FAILED", e);
            return List.of();
        } finally {
            em.close();
        }
    }

    // =====================================================================
    // CHI TIẾT HÓA ĐƠN
    // =====================================================================
    @SuppressWarnings("unchecked")
    public Map<String, Object> findChiTietHoaDon(int maHoaDon) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Map<String, Object> result = new HashMap<>();

            String headerSql = "SELECT " +
                    "  h.id AS hoaDonId, " +
                    "  c.soPhong, " +
                    "  c.dienTich, " +
                    "  cd.hoTen AS tenChuHo, " +
                    "  h.thang, " +
                    "  h.nam, " +
                    "  h.tongTien, " +
                    "  h.trangThaiThanhToan " +
                    "FROM dbo.hoaDon h " +
                    "JOIN dbo.canHo c ON c.id = h.maCanHo " +
                    "LEFT JOIN dbo.cuDan cd ON cd.maCanHo = c.id " +
                    "  AND cd.loaiCuDan = 'ChuHo' AND cd.trangThai = 'DangO' " +
                    "WHERE h.id = :maHoaDon";

            List<Object[]> list = em.createNativeQuery(headerSql)
                    .setParameter("maHoaDon", maHoaDon)
                    .getResultList();

            if (list.isEmpty()) {
                return null;
            }

            Object[] header = list.get(0);
            result.put("hoaDonId", header[0]);
            result.put("soPhong", header[1]);
            result.put("dienTich", header[2]);
            result.put("tenChuHo", header[3]);
            result.put("thang", header[4]);
            result.put("nam", header[5]);
            result.put("tongTien", header[6]);
            result.put("trangThaiThanhToan", header[7]);

            List<ChiTietHoaDon> chiTietList = em.createQuery(
                            "SELECT ct FROM ChiTietHoaDon ct WHERE ct.maHoaDon = :maHoaDon ORDER BY ct.id ASC",
                            ChiTietHoaDon.class)
                    .setParameter("maHoaDon", maHoaDon)
                    .getResultList();

            result.put("chiTietList", chiTietList);
            return result;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "findChiTietHoaDon FAILED", e);
            return null;
        } finally {
            em.close();
        }
    }

    // =====================================================================
    // THỐNG KÊ KỲ (điều kiện động + ép kiểu an toàn)
    // =====================================================================
    public Map<String, Object> thongKeKy(Integer thang, Integer nam) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Map<String, Object> stats = new HashMap<>();

            StringBuilder sql = new StringBuilder(
                    "SELECT " +
                            "  COUNT(h.id) AS soHoaDon, " +
                            "  ISNULL(SUM(h.tongTien), 0) AS tongPhaiThu, " +
                            "  ISNULL(SUM(CASE WHEN h.trangThaiThanhToan = 'DaThanhToan' THEN h.tongTien ELSE 0 END), 0) AS tongDaThu, " +
                            "  ISNULL(SUM(CASE WHEN h.trangThaiThanhToan <> 'DaThanhToan' THEN h.tongTien ELSE 0 END), 0) AS tongConNo " +
                            "FROM dbo.hoaDon h " +
                            "WHERE 1=1 ");

            if (thang != null) sql.append(" AND h.thang = :thang");
            if (nam != null) sql.append(" AND h.nam = :nam");

            Query q = em.createNativeQuery(sql.toString());
            if (thang != null) q.setParameter("thang", thang);
            if (nam != null) q.setParameter("nam", nam);

            Object[] row = (Object[]) q.getSingleResult();

            stats.put("soHoaDon", ((Number) row[0]).intValue());
            stats.put("tongPhaiThu", toBigDecimal(row[1]));
            stats.put("tongDaThu", toBigDecimal(row[2]));
            stats.put("tongConNo", toBigDecimal(row[3]));

            return stats;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "thongKeKy FAILED", e);
            Map<String, Object> defaultStats = new HashMap<>();
            defaultStats.put("soHoaDon", 0);
            defaultStats.put("tongPhaiThu", BigDecimal.ZERO);
            defaultStats.put("tongDaThu", BigDecimal.ZERO);
            defaultStats.put("tongConNo", BigDecimal.ZERO);
            return defaultStats;
        } finally {
            em.close();
        }
    }

    // =====================================================================
    // DÀNH CHO ROLE CƯ DÂN
    // =====================================================================
    @SuppressWarnings("unchecked")
    public List<Object[]> findHoaDonTheoCanHo(int maCanHo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = "SELECT " +
                    "  h.id AS hoaDonId, " +
                    "  h.thang, " +
                    "  h.nam, " +
                    "  h.tongTien, " +
                    "  h.trangThaiThanhToan, " +
                    "  ISNULL(SUM(CASE WHEN gd.trangThai = 'ThanhCong' THEN gd.soTien ELSE 0 END), 0) AS daThu, " +
                    "  (h.tongTien - ISNULL(SUM(CASE WHEN gd.trangThai = 'ThanhCong' THEN gd.soTien ELSE 0 END), 0)) AS conNo, " +
                    "  ISNULL(SUM(CASE WHEN gd.phuongThuc = 'QR' AND gd.trangThai = 'ChoXacNhan' THEN 1 ELSE 0 END), 0) AS countPendingQR " +
                    "FROM dbo.hoaDon h " +
                    "LEFT JOIN dbo.giaoDichThanhToan gd ON gd.maHoaDon = h.id " +
                    "WHERE h.maCanHo = :maCanHo " +
                    "GROUP BY h.id, h.thang, h.nam, h.tongTien, h.trangThaiThanhToan " +
                    "ORDER BY h.nam DESC, h.thang DESC";

            return em.createNativeQuery(sql)
                    .setParameter("maCanHo", maCanHo)
                    .getResultList();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "findHoaDonTheoCanHo FAILED", e);
            return List.of();
        } finally {
            em.close();
        }
    }

    public boolean hoaDonThuocCanHo(int maHoaDon, int maCanHo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(h) FROM HoaDon h WHERE h.id = :maHoaDon AND h.maCanHo = :maCanHo",
                            Long.class)
                    .setParameter("maHoaDon", maHoaDon)
                    .setParameter("maCanHo", maCanHo)
                    .getSingleResult();
            return count != null && count > 0;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "hoaDonThuocCanHo FAILED", e);
            return false;
        } finally {
            em.close();
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> findChiTietChoCuDan(int maHoaDon) {
        Map<String, Object> result = findChiTietHoaDon(maHoaDon);
        if (result == null) return null;

        EntityManager em = JPAUtil.getEntityManager();
        try {
            String gdSql = "SELECT " +
                    "  gd.id, " +
                    "  gd.soTien, " +
                    "  gd.phuongThuc, " +
                    "  gd.trangThai, " +
                    "  gd.thoiGianTao, " +
                    "  gd.maGiaoDichNganHang " +
                    "FROM dbo.giaoDichThanhToan gd " +
                    "WHERE gd.maHoaDon = :maHoaDon " +
                    "ORDER BY gd.thoiGianTao DESC";

            List<Object[]> giaoDichList = em.createNativeQuery(gdSql)
                    .setParameter("maHoaDon", maHoaDon)
                    .getResultList();

            result.put("giaoDichList", giaoDichList);

            // Tính số tiền còn nợ và giao dịch QR đang chờ xác nhận
            GiaoDichThanhToanDAO gdDAO = new GiaoDichThanhToanDAO();
            result.put("soConNo", gdDAO.tinhSoConNo(maHoaDon));

            boolean hasPendingQR = false;
            for (Object[] gdRow : giaoDichList) {
                String pt = (String) gdRow[2];
                String tt = (String) gdRow[3];
                if ("QR".equalsIgnoreCase(pt) && "ChoXacNhan".equalsIgnoreCase(tt)) {
                    hasPendingQR = true;
                    result.put("pendingRefCode", gdRow[5]);
                    result.put("pendingAmount", gdRow[1]);
                    break;
                }
            }
            result.put("hasPendingQR", hasPendingQR);

            return result;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "findChiTietChoCuDan FAILED", e);
            return result;
        } finally {
            em.close();
        }
    }

    // =====================================================================
    // CĂN HỘ CÒN NỢ (đã sửa GROUP BY theo h.id)
    // =====================================================================
    @SuppressWarnings("unchecked")
    public List<Object[]> findCanHoConNo(int thang, int nam) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = "SELECT " +
                    "  c.id AS maCanHo, " +
                    "  c.soPhong, " +
                    "  ISNULL(cd.hoTen, N'Chưa có chủ hộ') AS tenChuHo, " +
                    "  h.tongTien, " +
                    "  ISNULL(SUM(CASE WHEN g.trangThai = 'ThanhCong' THEN g.soTien ELSE 0 END), 0) AS daThu, " +
                    "  (h.tongTien - ISNULL(SUM(CASE WHEN g.trangThai = 'ThanhCong' THEN g.soTien ELSE 0 END), 0)) AS conNo " +
                    "FROM dbo.hoaDon h " +
                    "JOIN dbo.canHo c ON c.id = h.maCanHo " +
                    "LEFT JOIN dbo.cuDan cd ON cd.maCanHo = c.id " +
                    "  AND cd.loaiCuDan = 'ChuHo' AND cd.trangThai = 'DangO' " +
                    "LEFT JOIN dbo.giaoDichThanhToan g ON g.maHoaDon = h.id " +
                    "WHERE h.thang = :thang AND h.nam = :nam " +
                    "GROUP BY c.id, c.soPhong, cd.hoTen, h.id, h.tongTien " +
                    "HAVING (h.tongTien - ISNULL(SUM(CASE WHEN g.trangThai = 'ThanhCong' THEN g.soTien ELSE 0 END), 0)) > 0.01 " +
                    "ORDER BY c.soPhong";

            return em.createNativeQuery(sql)
                    .setParameter("thang", thang)
                    .setParameter("nam", nam)
                    .getResultList();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "findCanHoConNo FAILED", e);
            return List.of();
        } finally {
            em.close();
        }
    }

    // =====================================================================
    // GỬI NHẮC PHÍ
    // =====================================================================
    public String guiNhacPhi(int thang, int nam, int maNhanVien) {
        List<Object[]> dsConNo = findCanHoConNo(thang, nam);
        if (dsConNo.isEmpty()) {
            return "Không có căn hộ nào còn nợ phí trong kỳ T" + thang + "/" + nam + ".";
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        int sentCount = 0;
        int skippedCount = 0;

        java.time.LocalDateTime sevenDaysAgo = java.time.LocalDateTime.now().minusDays(7);
        java.sql.Timestamp sevenDaysAgoTs = java.sql.Timestamp.valueOf(sevenDaysAgo);

        try {
            tx.begin();

            for (Object[] r : dsConNo) {
                int maCanHo = ((Number) r[0]).intValue();
                String soPhong = (String) r[1];
                double tongTien = ((Number) r[3]).doubleValue();
                double daThu = ((Number) r[4]).doubleValue();
                double conNo = ((Number) r[5]).doubleValue();

                // Chống gửi trùng: cùng căn hộ, cùng kỳ, trong vòng 7 ngày
                String checkSql = "SELECT COUNT(t.id) FROM dbo.thongBao t " +
                        "WHERE t.doiTuong = 'CanHo' AND t.maCanHo = :maCanHo " +
                        "  AND t.loaiThongBao = 'NhacPhi' " +
                        "  AND t.tieuDe LIKE :tieuDeKey " +
                        "  AND t.ngayTao >= :sevenDaysAgo";

                Number numExist = (Number) em.createNativeQuery(checkSql)
                        .setParameter("maCanHo", maCanHo)
                        .setParameter("tieuDeKey", "%Nhắc phí tháng " + thang + "/" + nam + "%")
                        .setParameter("sevenDaysAgo", sevenDaysAgoTs)
                        .getSingleResult();

                if (numExist != null && numExist.intValue() > 0) {
                    skippedCount++;
                    continue;
                }

                entity.ThongBao tb = new entity.ThongBao();
                tb.setMaNhanVien(maNhanVien);
                tb.setDoiTuong("CanHo");
                tb.setMaCanHo(maCanHo);
                tb.setLoaiThongBao("NhacPhi");
                tb.setTieuDe("Nhắc phí tháng " + thang + "/" + nam);

                String noiDung = "Kính gửi cư dân căn hộ " + soPhong + ",\n\n" +
                        "Ban Quản lý xin thông báo nhắc phí dịch vụ kỳ Tháng " + thang + "/" + nam + ":\n" +
                        "• Tổng tiền hóa đơn: " + util.DisplayUtil.formatTienDouble(tongTien) + "\n" +
                        "• Đã thanh toán: " + util.DisplayUtil.formatTienDouble(daThu) + "\n" +
                        "• Số tiền còn nợ: " + util.DisplayUtil.formatTienDouble(conNo) + "\n\n" +
                        "Rất mong Quý cư dân hoàn tất thanh toán để đảm bảo duy trì các dịch vụ tiện ích.";

                tb.setNoiDung(noiDung);
                tb.setNgayTao(new java.util.Date());

                em.persist(tb);
                sentCount++;
            }

            tx.commit();

            StringBuilder msg = new StringBuilder();
            msg.append("Đã gửi thành công ").append(sentCount)
                    .append(" thông báo nhắc phí cho kỳ T").append(thang).append("/").append(nam).append(".");
            if (skippedCount > 0) {
                msg.append(" (Bỏ qua ").append(skippedCount)
                        .append(" căn hộ do đã được gửi nhắc phí trong vòng 7 ngày qua).");
            }
            return msg.toString();

        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "guiNhacPhi FAILED", e);
            return "Lỗi khi gửi thông báo nhắc phí: " + extractRootMessage(e);
        } finally {
            em.close();
        }
    }

    // =====================================================================
    // TIỆN ÍCH
    // =====================================================================
    private BigDecimal toBigDecimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        if (o instanceof BigDecimal) return (BigDecimal) o;
        return new BigDecimal(o.toString());
    }

    private String extractRootMessage(Throwable e) {
        Throwable cause = e;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        String msg = cause.getMessage();
        if (msg == null || msg.isBlank()) msg = e.getMessage();
        if (msg == null) msg = e.getClass().getSimpleName();
        return msg.length() > 500 ? msg.substring(0, 500) + "..." : msg;
    }
}