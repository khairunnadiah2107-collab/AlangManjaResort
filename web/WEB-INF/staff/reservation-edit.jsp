<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Edit reservation"/>
<c:set var="heading" value="Edit"/><c:set var="accent" value="reservation"/>
<c:set var="subtitle" value="Reservation ${b.code}"/>
<c:set var="narrow" value="narrow"/>
<%@include file="/_head.jspf"%>
<ul class="rows">
  <li><span>Booking</span><strong>${b.code}</strong></li>
  <li><span>Guest</span><strong><c:out value="${b.guestName}"/></strong></li>
  <li><span>Status</span><strong><span class="st ${b.status}">${fn:replace(b.status, '_', ' ')}</span></strong></li>
  <li><span>Payment</span><strong><span class="st ${b.paymentStatus}">${fn:replace(b.paymentStatus, '_', ' ')}</span></strong></li>
  <li><span>Current total</span><strong>RM <fmt:formatNumber value="${b.total}" minFractionDigits="2"/></strong></li>
</ul>
<c:if test="${b.paymentStatus == 'paid'}"><p class="note warn">This reservation is already paid. If the new dates or accommodation change the total, the paid amount will not change automatically.</p></c:if>
<c:set var="selAcc" value="${empty param.accId ? b.accId : param.accId}"/>
<form method="post" action="${ctx}/staff/reservations/edit">
  <input type="hidden" name="id" value="${b.id}">
  <label>Accommodation
    <select name="accId" id="accId"><c:forEach var="a" items="${accs}"><option value="${a.id}" data-daily="${a.daily}" ${selAcc == a.id ? 'selected' : ''}><c:out value="${a.name}"/> - RM <fmt:formatNumber value="${a.price}" minFractionDigits="2"/>/${a.unit} (max ${a.capacity})</option></c:forEach></select>
  </label>
  <label><span id="inLabel">Check-in date</span> <input type="date" name="checkIn" value="<c:out value='${empty param.checkIn ? b.checkIn : param.checkIn}'/>" required></label>
  <label><span id="outLabel">Check-out date</span> <input type="date" name="checkOut" id="checkOut" value="<c:out value='${empty param.checkOut ? b.lastDay : param.checkOut}'/>" data-daily="${empty param.checkOut ? b.daily : ''}" required></label>
  <label>Number of guests <input type="number" name="guests" min="1" value="<c:out value='${empty param.guests ? b.guests : param.guests}'/>" required></label>
  <p class="hint">The system checks availability and recalculates the total (number of nights or days x price) when you save.</p>
  <button class="btn" type="submit">Save changes</button>
  <a class="btn ghost2" href="${ctx}/staff/reservations">Cancel</a>
</form>
<script>
(function () {
  var sel = document.getElementById('accId'), end = document.getElementById('checkOut');
  function isDaily() { return sel.options[sel.selectedIndex].dataset.daily === 'true'; }
  /* what the value in the box currently means; after a failed save it matches the chosen option */
  var shownAsDaily = end.dataset.daily ? end.dataset.daily === 'true' : isDaily();

  function refresh() {
    var daily = isDaily();
    document.getElementById('inLabel').textContent = daily ? 'First day' : 'Check-in date';
    document.getElementById('outLabel').textContent = daily ? 'Last day' : 'Check-out date';
    /* switching between overnight and day use keeps the same number of nights / days */
    if (daily !== shownAsDaily && end.value) {
      var d = new Date(end.value);
      d.setUTCDate(d.getUTCDate() + (daily ? -1 : 1));
      end.value = d.toISOString().slice(0, 10);
    }
    shownAsDaily = daily;
  }
  sel.addEventListener('change', refresh);
  refresh();
})();
</script>
<%@include file="/_foot.jspf"%>
