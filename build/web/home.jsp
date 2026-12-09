<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Home"/>
<%@include file="_head.jspf"%>
<section class="hero">
  <h1>Sleep beside the river.</h1>
  <p>Chalets, campsites and gazebos at Alang Manja Resort. Choose your dates and we confirm your stay.</p>
  <a class="btn" href="${pageContext.request.contextPath}/accommodation">Book a stay</a>
</section>
<h2>Where you can stay</h2>
<ul class="rows"><c:forEach var="a" items="${accommodations}">
  <li><div><strong><c:out value="${a.name}"/></strong><p><c:out value="${a.description}"/> Sleeps up to ${a.capacity}.</p></div>
  <div class="price">RM <fmt:formatNumber value="${a.price}" minFractionDigits="2"/><small>per night</small></div></li>
</c:forEach></ul>
<h2>Current promotions</h2>
<ul class="rows"><c:forEach var="p" items="${promotions}">
  <li><div><strong><c:out value="${p.title}"/></strong><p><c:out value="${p.description}"/></p></div><div class="price">${p.discount}% off</div></li>
</c:forEach></ul>
<%@include file="_foot.jspf"%>
