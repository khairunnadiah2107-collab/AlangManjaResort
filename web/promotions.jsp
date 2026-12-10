<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Promotions"/>
<c:set var="heading" value="Special"/><c:set var="accent" value="promotions"/>
<c:set var="subtitle" value="Deals and discounts for our guests"/>
<%@include file="_head.jspf"%>
<c:if test="${empty promotions}"><div class="empty"><p>No active promotions right now. Please check back soon.</p></div></c:if>
<div class="card-container">
<c:forEach var="p" items="${promotions}">
  <div class="card">
    <span class="promotion-badge">${p.discount}% off</span>
    <h3><c:out value="${p.title}"/></h3>
    <p><c:out value="${p.description}"/></p>
    <p class="capacity">Valid until ${p.validUntil}</p>
  </div>
</c:forEach>
</div>
<%@include file="_foot.jspf"%>
