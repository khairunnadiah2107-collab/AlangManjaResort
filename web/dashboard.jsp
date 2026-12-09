<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Dashboard"/>
<%@include file="_head.jspf"%>
<h1>Welcome, <c:out value="${sessionScope.user.name}"/></h1>
<p>What would you like to do today?</p>
<div class="tiles">
  <a class="tile" href="${pageContext.request.contextPath}/bookings"><span class="ico" aria-hidden="true">&#128203;</span><strong>My bookings</strong><span class="desc">Track reservations, pay and leave reviews.</span><span class="go">View bookings &rarr;</span></a>
  <a class="tile primary" href="${pageContext.request.contextPath}/accommodation"><span class="ico" aria-hidden="true">&#127957;</span><strong>Book a stay</strong><span class="desc">Chalets, campsites and gazebos by the river.</span><span class="go">Book now &rarr;</span></a>
  <a class="tile" href="${pageContext.request.contextPath}/bbq"><span class="ico" aria-hidden="true">&#128293;</span><strong>BBQ packages</strong><span class="desc">Add a BBQ set to your confirmed stay.</span><span class="go">Order BBQ &rarr;</span></a>
  <a class="tile" href="${pageContext.request.contextPath}/promotions"><span class="ico" aria-hidden="true">&#127991;</span><strong>Promotions</strong><span class="desc">Special deals and discounts for guests.</span><span class="go">See deals &rarr;</span></a>
  <a class="tile" href="${pageContext.request.contextPath}/lostfound"><span class="ico" aria-hidden="true">&#128270;</span><strong>Lost &amp; found</strong><span class="desc">Report a lost item or check its status.</span><span class="go">Open &rarr;</span></a>
  <a class="tile" href="${pageContext.request.contextPath}/profile"><span class="ico" aria-hidden="true">&#128100;</span><strong>My profile</strong><span class="desc">Update your name, phone and email.</span><span class="go">Edit profile &rarr;</span></a>
</div>
<%@include file="_foot.jspf"%>
