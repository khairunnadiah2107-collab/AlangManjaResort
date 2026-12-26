<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Accommodation"/>
<c:set var="heading" value="Our"/><c:set var="accent" value="accommodations"/>
<c:set var="subtitle" value="Choose your perfect stay at Alang Manja Resort"/>
<%@include file="_head.jspf"%>
<div class="card-container">
<c:forEach var="a" items="${accommodations}" varStatus="s">
  <div class="card has-img">
    <img class="card-image" src="${ctx}/images/alang-manja.jpg" alt="<c:out value='${a.name}'/>" style="object-position:${s.index % 3 == 0 ? 'center' : (s.index % 3 == 1 ? 'left center' : 'right center')}">
    <span class="tag">${a.type}</span>
    <h3><c:out value="${a.name}"/></h3>
    <p><c:out value="${a.description}"/></p>
    <span class="price">RM <fmt:formatNumber value="${a.price}" minFractionDigits="2"/> <small>per night</small></span>
    <p class="capacity">Capacity: ${a.capacity} guests</p>
    <a class="btn small" href="${ctx}/reservation?acc=${a.id}">Book now</a>
  </div>
</c:forEach>
</div>
<%@include file="_foot.jspf"%>
