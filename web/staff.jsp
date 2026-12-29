<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Staff dashboard"/>
<c:set var="heading" value="Staff"/><c:set var="accent" value="dashboard"/>
<c:set var="subtitle" value="Manage Alang Manja Resort operations"/>
<%@include file="_head.jspf"%>
<div class="stats-row">
  <div class="stat-card"><h3>${totalBookings}</h3><p>Total bookings</p></div>
  <div class="stat-card"><h3 style="color:var(--warn)">${waiting}</h3><p>Pending bookings</p></div>
  <div class="stat-card"><h3>${totalUsers}</h3><p>Registered users</p></div>
  <div class="stat-card"><h3 style="color:var(--green-mid)">RM <fmt:formatNumber value="${revenue}" minFractionDigits="2"/></h3><p>Total revenue</p></div>
</div>
<div class="dashboard-grid">
  <div class="dashboard-card"><span class="icon"><i class="fas fa-calendar-check"></i></span><h3>Manage reservations</h3><p>View all reservations, edit their details or delete them.</p><a href="${ctx}/staff/reservations" class="btn small">Open</a></div>
  <div class="dashboard-card ${toVerify > 0 ? 'attention' : ''}"><c:if test="${toVerify > 0}"><span class="badge-count">${toVerify} waiting</span></c:if><span class="icon"><i class="fas fa-receipt"></i></span><h3>Verify payment</h3><p>Check customer receipts and approve or reject payments.</p><a href="${ctx}/staff/payments" class="btn small">Open</a></div>
  <div class="dashboard-card"><span class="icon"><i class="fas fa-bed"></i></span><h3>Manage accommodations availability</h3><p>Switch stays on or off and update prices.</p><a href="${ctx}/staff/accommodations" class="btn small">Open</a></div>
  <div class="dashboard-card"><span class="icon"><i class="fas fa-tags"></i></span><h3>Manage promotions</h3><p>Add, edit or switch off special offers.</p><a href="${ctx}/staff/promotions" class="btn small">Open</a></div>
  <div class="dashboard-card"><span class="icon"><i class="fas fa-search"></i></span><h3>Manage lost and found reports</h3><p>Review guest reports and update their status.</p><a href="${ctx}/staff/lostfound" class="btn small">Open</a></div>
  <div class="dashboard-card"><span class="icon"><i class="fas fa-chart-line"></i></span><h3>Generate reports</h3><p>Create daily and monthly reservation reports.</p><a href="${ctx}/staff/reports" class="btn small">Open</a></div>
</div>
<%@include file="_foot.jspf"%>
