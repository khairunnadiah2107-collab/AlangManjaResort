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
    <select name="accId" id="accId"><c:forEach var="a" items="${accs}"><option value="${a.id}" data-capacity="${a.capacity}" ${selAcc == a.id ? 'selected' : ''}><c:out value="${a.name}"/> - RM <fmt:formatNumber value="${a.price}" minFractionDigits="2"/>/night (max ${a.capacity})</option></c:forEach></select>
  </label>
  <label>Check-in date <input type="date" name="checkIn" value="<c:out value='${empty param.checkIn ? b.checkIn : param.checkIn}'/>" required></label>
  <label>Check-out date <input type="date" name="checkOut" value="<c:out value='${empty param.checkOut ? b.checkOut : param.checkOut}'/>" required></label>
  <label>Number of guests <span id="capNote" class="muted"></span> <input type="number" name="guests" id="guests" min="1" value="<c:out value='${empty param.guests ? b.guests : param.guests}'/>" required></label>
  <script>
    // The number of guests can never be more than the capacity of the chosen accommodation
    // (to allow more guests, staff change the capacity on the Accommodations page first).
    (function () {
      var sel = document.getElementById('accId'), guests = document.getElementById('guests'), note = document.getElementById('capNote');
      function limit() {
        var cap = parseInt(sel.options[sel.selectedIndex].getAttribute('data-capacity'), 10);
        guests.max = cap;
        note.textContent = '(1 to ' + cap + ')';
        if (parseInt(guests.value, 10) > cap) guests.value = cap;
      }
      sel.addEventListener('change', limit);
      limit();
    })();
  </script>
  <p class="hint">The system checks availability and recalculates the total (nights x price per night) when you save.</p>
  <button class="btn" type="submit">Save changes</button>
  <a class="btn ghost2" href="${ctx}/staff/reservations">Cancel</a>
</form>
<%@include file="/_foot.jspf"%>
