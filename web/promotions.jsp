<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Promotions"/>
<%@include file="_head.jspf"%>
<h1>Promotions</h1>
<c:if test="${empty promotions}"><p>No active promotions right now.</p></c:if>
<ul class="rows"><c:forEach var="p" items="${promotions}">
  <li><div><strong><c:out value="${p.title}"/></strong><p><c:out value="${p.description}"/> Valid until ${p.validUntil}.</p></div><div class="price">${p.discount}% off</div></li>
</c:forEach></ul>
<%@include file="_foot.jspf"%>
