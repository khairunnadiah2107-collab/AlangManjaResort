<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Accommodation"/>
<%@include file="_head.jspf"%>
<h1>Choose where to stay</h1>
<ul class="rows"><c:forEach var="a" items="${accommodations}">
  <li><div><strong><c:out value="${a.name}"/></strong> <span class="tag">${a.type}</span>
    <p><c:out value="${a.description}"/> Sleeps up to ${a.capacity}.</p></div>
  <div class="price">RM <fmt:formatNumber value="${a.price}" minFractionDigits="2"/><small>per night</small>
    <a class="btn small" href="${pageContext.request.contextPath}/reservation?acc=${a.id}">Book now</a></div></li>
</c:forEach></ul>
<%@include file="_foot.jspf"%>
