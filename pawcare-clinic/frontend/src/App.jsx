import { useEffect, useState } from "react";
import {
  cancelStay, completeStay, createStay, fetchDailyReport, fetchHealth,
  fetchHistory, fetchStays, rescheduleStay,
} from "./api/staysApi";

const INITIAL_FORM = {
  petName: "", ownerName: "", kennelType: "SMALL",
  checkInDate: "2026-12-24", nights: 2,
};

const money = (value) => Number(value || 0).toLocaleString("vi-VN") + " đ";

export default function App() {
  const [today, setToday] = useState("...");
  const [stays, setStays] = useState([]);
  const [form, setForm] = useState(INITIAL_FORM);
  const [statusFilter, setStatusFilter] = useState("");
  const [petNameFilter, setPetNameFilter] = useState("");
  const [banner, setBanner] = useState(null);
  const [historyById, setHistoryById] = useState({});
  const [dateById, setDateById] = useState({});
  const [codeById, setCodeById] = useState({});
  const [reportDate, setReportDate] = useState("2026-12-20");
  const [report, setReport] = useState(null);

  async function refreshList(nextStatus = statusFilter, nextPetName = petNameFilter) {
    try {
      const [healthData, staysData] = await Promise.all([
        fetchHealth(), fetchStays({ status: nextStatus, petName: nextPetName }),
      ]);
      setToday(healthData.today);
      setStays(staysData.stays);
    } catch (err) {
      setBanner({ type: "err", text: err.message });
    }
  }

  useEffect(() => { refreshList(); }, []);

  async function handleCreate(event) {
    event.preventDefault();
    try {
      const data = await createStay({ ...form, nights: Number(form.nights) });
      setBanner({ type: "ok", text: `Đã tạo đơn #${data.stay.id}` });
      setForm(INITIAL_FORM);
      await refreshList();
    } catch (err) { setBanner({ type: "err", text: err.message }); }
  }

  async function handleCancel(stay) {
    if (!window.confirm(`Bạn có chắc muốn huỷ đơn #${stay.id}?`)) return;
    try {
      await cancelStay(stay.id);
      setBanner({ type: "ok", text: `Đã huỷ đơn #${stay.id}` });
      await refreshList();
    } catch (err) { setBanner({ type: "err", text: err.message }); }
  }

  async function handleReschedule(stay) {
    try {
      const data = await rescheduleStay(stay.id, dateById[stay.id] || "");
      setBanner({ type: "ok", text: `Đã đổi ngày đơn #${stay.id}. Phí lần này: ${money(data.fee)}` });
      await refreshList();
      const history = await fetchHistory(stay.id);
      setHistoryById((current) => ({ ...current, [stay.id]: history.history }));
    } catch (err) { setBanner({ type: "err", text: err.message }); }
  }

  async function handleHistory(stay) {
    try {
      const data = await fetchHistory(stay.id);
      setHistoryById((current) => ({ ...current, [stay.id]: data.history }));
      setBanner({ type: "ok", text: `Đã tải lịch sử đổi lịch đơn #${stay.id}` });
    } catch (err) { setBanner({ type: "err", text: err.message }); }
  }

  async function handleComplete(stay) {
    try {
      const data = await completeStay(stay.id, codeById[stay.id] || "");
      setBanner({ type: "ok", text: `Đã hoàn tất đơn #${stay.id}. Giảm giá: ${money(data.stay.discount)}; thực thu: ${money(data.stay.finalAmount)}` });
      await refreshList();
    } catch (err) { setBanner({ type: "err", text: err.message }); }
  }

  async function handleReport(event) {
    event.preventDefault();
    try {
      setReport(await fetchDailyReport(reportDate));
      setBanner({ type: "ok", text: `Đã tải báo cáo ngày ${reportDate}` });
    } catch (err) {
      setReport(null);
      setBanner({ type: "err", text: err.message });
    }
  }

  return (
    <main>
      <h1>PawCare - Quản lý lịch lưu trú thú cưng</h1>
      <div className="meta">Ngày hệ thống (TODAY): {today}</div>
      {banner && <div className={`banner ${banner.type}`} role="status">{banner.text}</div>}

      <section className="card">
        <h2>Tạo đơn lưu trú mới</h2>
        <form className="form-grid" onSubmit={handleCreate}>
          <input placeholder="Tên thú cưng" value={form.petName} onChange={(e) => setForm({ ...form, petName: e.target.value })} required />
          <input placeholder="Tên chủ nuôi" value={form.ownerName} onChange={(e) => setForm({ ...form, ownerName: e.target.value })} required />
          <select value={form.kennelType} onChange={(e) => setForm({ ...form, kennelType: e.target.value })}>
            <option value="SMALL">Chuồng SMALL (200.000/đêm)</option>
            <option value="LARGE">Chuồng LARGE (250.000/đêm)</option>
          </select>
          <input type="date" value={form.checkInDate} onChange={(e) => setForm({ ...form, checkInDate: e.target.value })} required />
          <input type="number" min="1" max="30" value={form.nights} onChange={(e) => setForm({ ...form, nights: e.target.value })} required />
          <button type="submit">Đặt lịch</button>
        </form>
      </section>

      <section className="card">
        <h2>Danh sách đơn lưu trú</h2>
        <div className="filter-row">
          <input placeholder="Nhập tên thú cưng" value={petNameFilter} onChange={(e) => setPetNameFilter(e.target.value)} />
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="">Tất cả trạng thái</option>
            <option value="BOOKED">BOOKED</option>
            <option value="CANCELLED">CANCELLED</option>
            <option value="COMPLETED">COMPLETED</option>
          </select>
          <button type="button" onClick={() => refreshList(statusFilter, petNameFilter)}>Lọc</button>
        </div>
        <div className="table-wrap">
          <table>
            <thead><tr>
              <th>ID</th><th>Thú cưng</th><th>Chủ nuôi</th><th>Chuồng</th><th>Ngày nhận</th>
              <th>Số đêm</th><th>Tổng tiền</th><th>Phí đổi</th><th>Số lần đổi</th><th>Trạng thái</th><th>Thao tác</th>
            </tr></thead>
            <tbody>
              {stays.map((stay) => (
                <tr key={stay.id}>
                  <td>{stay.id}</td><td>{stay.petName}</td><td>{stay.ownerName}</td><td>{stay.kennelType}</td>
                  <td>{stay.checkInDate}</td><td>{stay.nights}</td><td>{money(stay.totalPrice)}</td>
                  <td>{money(stay.totalFee)}</td><td>{stay.rescheduleCount}</td><td>{stay.status}</td>
                  <td className="actions">
                    <div className="action-row">
                      <input aria-label={`Ngày mới đơn ${stay.id}`} type="date" value={dateById[stay.id] || ""} onChange={(e) => setDateById({ ...dateById, [stay.id]: e.target.value })} disabled={stay.status !== "BOOKED"} />
                      <button type="button" className="secondary" disabled={stay.status !== "BOOKED"} onClick={() => handleReschedule(stay)}>Đổi ngày</button>
                    </div>
                    <div className="action-row">
                      <input aria-label={`Mã ưu đãi đơn ${stay.id}`} placeholder="Mã ưu đãi" value={codeById[stay.id] || ""} onChange={(e) => setCodeById({ ...codeById, [stay.id]: e.target.value })} disabled={stay.status !== "BOOKED"} />
                      <button type="button" className="secondary" disabled={stay.status !== "BOOKED"} onClick={() => handleComplete(stay)}>Hoàn tất</button>
                    </div>
                    <div className="action-row">
                      <button type="button" className="secondary" onClick={() => handleHistory(stay)}>Lịch sử</button>
                      <button type="button" className="danger" disabled={stay.status !== "BOOKED"} onClick={() => handleCancel(stay)}>Huỷ</button>
                    </div>
                    {historyById[stay.id] && (
                      <div className="history">
                        {historyById[stay.id].length === 0 ? "Chưa có lịch sử đổi lịch" : historyById[stay.id].map((item) => (
                          <div key={item.id}>{item.oldDate} → {item.newDate}; báo trước {item.daysNotice} ngày; phí {money(item.fee)}; thực hiện {item.createdAt}</div>
                        ))}
                      </div>
                    )}
                  </td>
                </tr>
              ))}
              {stays.length === 0 && <tr><td colSpan="11">Không có đơn phù hợp</td></tr>}
            </tbody>
          </table>
        </div>
      </section>

      <section className="card">
        <h2>Báo cáo theo ngày</h2>
        <form className="filter-row" onSubmit={handleReport}>
          <input type="date" value={reportDate} onChange={(e) => setReportDate(e.target.value)} required />
          <button type="submit">Xem báo cáo</button>
        </form>
        {report && (
          <div className="report-grid">
            <div><h3>Công suất chuồng</h3>
              <p>SMALL: {report.occupancy.small.booked}/4 đơn, còn {report.occupancy.small.available} chỗ</p>
              <p>LARGE: {report.occupancy.large.booked}/4 đơn, còn {report.occupancy.large.available} chỗ</p>
            </div>
            <div><h3>Doanh thu ngày {report.date}</h3>
              <p>Số đơn hoàn tất: {report.revenue.completedCount}</p>
              <p>Tổng tiền: {money(report.revenue.totalPrice)}</p>
              <p>Tổng phí đổi: {money(report.revenue.totalFee)}</p>
              <p>Tổng giảm giá: {money(report.revenue.discount)}</p>
              <p>Thực thu: {money(report.revenue.finalAmount)}</p>
            </div>
          </div>
        )}
      </section>
    </main>
  );
}
