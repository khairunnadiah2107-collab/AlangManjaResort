<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Generate reports"/>
<c:set var="heading" value="Generate"/><c:set var="accent" value="reports"/>
<c:set var="subtitle" value="Daily and monthly summaries of reservations, revenue and BBQ orders"/>
<%@include file="/_head.jspf"%>
<c:set var="rtype" value="${empty param.type ? 'daily' : param.type}"/>
<form class="filter-form" method="get" action="${ctx}/staff/reports">
  <label>Report type
    <select name="type" id="rtype" onchange="toggleReportFields()">
      <option value="daily" ${rtype == 'daily' ? 'selected' : ''}>Daily report</option>
      <option value="monthly" ${rtype == 'monthly' ? 'selected' : ''}>Monthly report</option>
    </select></label>
  <label id="dateBox">Date <input type="date" name="date" value="<c:out value='${param.date}'/>"></label>
  <label id="monthBox">Month <input type="month" name="month" value="<c:out value='${param.month}'/>"></label>
  <button class="btn" type="submit">Generate report</button>
</form>
<script>
function toggleReportFields(){
  var t=document.getElementById('rtype').value;
  document.getElementById('dateBox').style.display=t==='daily'?'':'none';
  document.getElementById('monthBox').style.display=t==='monthly'?'':'none';
}
toggleReportFields();
</script>

<c:if test="${generated}">
  <div class="report-head"><h2><c:out value="${label}"/></h2><button class="btn small no-print" type="button" onclick="window.print()">Print report</button></div>
  <p class="muted" style="margin-bottom:18px">Reservations are counted by their check-in date. Revenue is the money staff have verified as received (it includes BBQ add-ons). BBQ orders are counted by BBQ date.</p>
  <div class="stats-row compact">
    <div class="stat-card"><h3>${sum.total}</h3><p>Reservations</p></div>
    <div class="stat-card"><h3 style="color:var(--green-mid)">${sum.confirmed}</h3><p>Confirmed</p></div>
    <div class="stat-card"><h3 style="color:var(--warn)">${sum.waiting}</h3><p>Pending</p></div>
    <div class="stat-card"><h3 style="color:var(--bad)">${sum.closed}</h3><p>Rejected / cancelled</p></div>
    <div class="stat-card"><h3>RM <fmt:formatNumber value="${sum.revenue}" minFractionDigits="2"/></h3><p>Revenue received</p></div>
    <div class="stat-card"><h3>${sum.bbqCount}</h3><p>BBQ orders</p></div>
    <div class="stat-card"><h3>RM <fmt:formatNumber value="${sum.bbqRevenue}" minFractionDigits="2"/></h3><p>BBQ sales</p></div>
  </div>

  <h2>By accommodation</h2>
  <c:choose>
  <c:when test="${empty byAcc}"><div class="empty"><p>No reservations in this period.</p></div></c:when>
  <c:otherwise><div class="scroll compact"><table>
    <tr><th>Accommodation</th><th>Reservations</th><th>Revenue received</th></tr>
    <c:forEach var="r" items="${byAcc}"><tr><td><c:out value="${r.name}"/></td><td>${r.count}</td><td class="nw">RM <fmt:formatNumber value="${r.revenue}" minFractionDigits="2"/></td></tr></c:forEach>
  </table></div></c:otherwise>
  </c:choose>

  <h2 class="mt">Reservations in this period</h2>
  <c:choose>
  <c:when test="${empty rows}"><div class="empty"><p>No reservations in this period.</p></div></c:when>
  <c:otherwise><div class="scroll compact"><table>
    <tr><th>Code</th><th>Guest</th><th>Accommodation</th><th>Dates</th><th>Total</th><th>Status</th><th>Payment</th></tr>
    <c:forEach var="b" items="${rows}"><tr>
      <td><strong>${b.code}</strong></td><td><c:out value="${b.guestName}"/></td><td><c:out value="${b.accName}"/></td>
      <td class="nw"><fmt:formatDate value="${b.checkIn}" pattern="dd/MM/yyyy"/><span class="muted">to <fmt:formatDate value="${b.checkOut}" pattern="dd/MM/yyyy"/></span></td><td class="nw">RM <fmt:formatNumber value="${b.total}" minFractionDigits="2"/></td>
      <td><span class="st ${b.status}">${fn:replace(b.status, '_', ' ')}</span></td>
      <td><span class="st ${b.paymentStatus}">${fn:replace(b.paymentStatus, '_', ' ')}</span></td>
    </tr></c:forEach>
  </table></div></c:otherwise>
  </c:choose>
</c:if>
<%@include file="/_foot.jspf"%>
