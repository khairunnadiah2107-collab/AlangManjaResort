<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Make a reservation"/>
<c:set var="heading" value="Reservation"/><c:set var="accent" value="details"/><c:set var="subtitle" value="Pick your dates and guests"/>
<c:set var="narrow" value="narrow"/>
<%@include file="_head.jspf"%>
  <jsp:useBean id="now" class="java.util.Date"/>
  <fmt:formatDate value="${now}" pattern="yyyy-MM-dd" var="today"/>
  <p>Book: <strong><c:out value="${acc.name}"/></strong> - RM <fmt:formatNumber value="${acc.price}" minFractionDigits="2"/> per night, up to ${acc.capacity} guests.</p>
  <form method="post" action="${ctx}/reservation">
    <input type="hidden" name="action" value="check"><input type="hidden" name="accId" value="${acc.id}">
    <label>Customer name <input type="text" value="<c:out value='${customer.name}'/>" readonly></label>
    <label>IC number <input type="text" value="<c:out value='${customer.ic}'/>" readonly></label>
    <label>Phone number <input type="text" value="<c:out value='${customer.phone}'/>" readonly></label>
    <label>Check-in date <input type="date" name="checkIn" id="checkIn" min="${today}" data-ranges="<c:out value='${bookedRanges}'/>" value="<c:out value='${param.checkIn}'/>" required></label>
    <label>Check-out date <input type="date" name="checkOut" id="checkOut" min="${today}" value="<c:out value='${param.checkOut}'/>" required></label>
    <p class="legend-note">Greyed-out dates are not available.</p>
    <label>Number of guests (1 to ${acc.capacity}) <input type="number" name="guests" min="1" max="${acc.capacity}" value="<c:out value='${empty param.guests ? 1 : param.guests}'/>" required></label>
    <button class="btn" type="submit">Check availability</button>
  </form>
  <p style="text-align:center;margin-top:20px;font-size:14px"><a href="${ctx}/accommodation" style="font-weight:700">Back to accommodation</a></p>

  <script>
    document.addEventListener('DOMContentLoaded', function () {
      var inEl = document.getElementById('checkIn'), outEl = document.getElementById('checkOut');
      var inFp = inEl._flatpickr, outFp = outEl._flatpickr;
      if (!inFp || !outFp) return;
      var ranges = [];
      try { ranges = JSON.parse(inEl.getAttribute('data-ranges') || '[]'); } catch (e) { }
      var today = inEl.getAttribute('min');

      function addDays(iso, n) {
        var d = new Date(iso + 'T00:00:00'); d.setDate(d.getDate() + n);
        return flatpickr.formatDate(d, 'Y-m-d');
      }

      // A stay uses the nights from check-in up to the night before check-out.
      inFp.set('disable', ranges.map(function (r) { return { from: r.in, to: addDays(r.out, -1) }; }));

      function update() {
        var v = inEl.value;
        if (!v) { outFp.set('minDate', addDays(today, 1)); outFp.set('maxDate', null); return; }
        outFp.set('minDate', addDays(v, 1));
        var next = null;                                   // the next guest's check-in day is the latest possible check-out
        ranges.forEach(function (r) { if (r.in > v && (next === null || r.in < next)) next = r.in; });
        outFp.set('maxDate', next);
        if (outEl.value && (outEl.value <= v || (next && outEl.value > next))) outFp.clear();
      }
      inFp.config.onChange.push(update);
      update();
    });
  </script>
<%@include file="_foot.jspf"%>