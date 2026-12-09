<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Write a review"/>
<c:set var="narrow" value="narrow"/>
<%@include file="_head.jspf"%>
<h1>Your feedback (${b.code})</h1>
<c:choose>
<c:when test="${not empty existing}">
  <p class="note ok">You have already reviewed this booking. Thank you for your feedback.</p>
  <p>Your rating: <strong>${existing.rating} / 5</strong></p><p><c:out value="${existing.comment}"/></p>
  <a class="btn" href="${pageContext.request.contextPath}/bookings">Back to My bookings</a>
</c:when>
<c:otherwise>
<form method="post" action="${pageContext.request.contextPath}/review">
  <input type="hidden" name="booking" value="${b.id}">
  <fieldset><legend>Rating (1 to 5 stars)</legend>
    <c:forEach var="n" begin="1" end="5"><label class="inl"><input type="radio" name="rating" value="${n}" required> ${n} &#9733;</label></c:forEach>
  </fieldset>
  <label>Your comment <textarea name="comment" rows="4" maxlength="500" required></textarea></label>
  <button class="btn" type="submit">Submit review</button>
</form>
</c:otherwise>
</c:choose>
<%@include file="_foot.jspf"%>
