<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Accommodation"/>
<c:set var="heading" value="Our"/><c:set var="accent" value="accommodation"/>
<c:set var="subtitle" value="Choose your perfect stay or day out at Alang Manja Resort"/>
<%@include file="_head.jspf"%>
<c:if test="${empty accommodations}"><div class="empty"><p>No accommodation is open for booking right now.</p></div></c:if>

<%-- Groups in a fixed order; "other" catches any extra type staff may add --%>
<c:forTokens var="group" items="chalet,campsite,gazebo,picnic area,other" delims=",">
  <c:set var="count" value="0"/>
  <c:forEach var="a" items="${accommodations}">
    <c:set var="t" value="${fn:toLowerCase(a.type)}"/>
    <c:set var="key" value="${t == 'chalet' || t == 'campsite' || t == 'gazebo' || t == 'picnic area' ? t : 'other'}"/>
    <c:if test="${key == group}">
      <c:if test="${count == 0}">
        <section class="acc-group">
        <h2>${group == 'chalet' ? 'Chalet Rooms' : group == 'campsite' ? 'Campsite' : group == 'gazebo' ? 'Gazebo' : group == 'picnic area' ? 'Picnic Area' : 'Other'}</h2>
        <div class="card-container acc-grid">
      </c:if>
      <c:set var="count" value="${count + 1}"/>
      <c:set var="photo" value="${empty a.image ? 'alang-manja.jpg' : a.image}"/>
      <article class="card has-img acc-card">
        <img class="card-image" src="${ctx}/images/<c:out value='${photo}'/>" alt="<c:out value='${a.name}'/>">
        <h3><c:out value="${a.name}"/></h3>
        <span class="price">RM <fmt:formatNumber value="${a.price}" minFractionDigits="2"/> <small>per ${a.unit}</small></span>
        <p class="capacity">Capacity: ${a.capacityLabel} persons</p>
        <p><c:out value="${a.description}"/></p>
        <c:if test="${not empty a.facilities}"><p class="facility-line"><strong>Facilities:</strong> <c:out value="${a.facilities}"/></p></c:if>
        <div class="acc-actions">
          <button type="button" class="btn small ghost2" data-dialog="acc-${a.id}">Details</button>
          <a class="btn small" href="${ctx}/reservation?acc=${a.id}">Book now</a>
        </div>
        <dialog class="acc-dialog" id="acc-${a.id}" aria-labelledby="acc-title-${a.id}">
          <h3 id="acc-title-${a.id}"><c:out value="${a.name}"/></h3>
          <p><c:out value="${a.description}"/></p>
          <ul class="rows">
            <li><span>Price</span><strong>RM <fmt:formatNumber value="${a.price}" minFractionDigits="2"/> per ${a.unit}</strong></li>
            <li><span>Capacity</span><strong>${a.capacityLabel} persons</strong></li>
            <li><span>Booking</span><strong>${a.daily ? 'Day use, choose your date' : 'Overnight, check-in and check-out'}</strong></li>
          </ul>
          <c:if test="${not empty a.facilities}">
            <h4>Facilities</h4>
            <ul class="facility-list"><c:forTokens var="f" items="${a.facilities}" delims=","><li><c:out value="${fn:trim(f)}"/></li></c:forTokens></ul>
          </c:if>
          <div class="acc-actions">
            <button type="button" class="btn small ghost2" data-close>Close</button>
            <a class="btn small" href="${ctx}/reservation?acc=${a.id}">Book now</a>
          </div>
        </dialog>
      </article>
    </c:if>
  </c:forEach>
  <c:if test="${count > 0}"></div></section></c:if>
</c:forTokens>

<script>
document.querySelectorAll('[data-dialog]').forEach(function (b) {
  b.addEventListener('click', function () { document.getElementById(b.dataset.dialog).showModal(); });
});
document.querySelectorAll('.acc-dialog').forEach(function (d) {
  d.querySelector('[data-close]').addEventListener('click', function () { d.close(); });
  d.addEventListener('click', function (e) { if (e.target === d) d.close(); });   /* click outside */
});
</script>
<%@include file="_foot.jspf"%>
