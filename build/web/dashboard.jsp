<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Dashboard"/>
<c:set var="heading" value="My"/><c:set var="accent" value="dashboard"/>
<c:set var="subtitle" value="Welcome back, ${sessionScope.user.name}"/>
<%@include file="_head.jspf"%>
<div class="dashboard-grid">
  <div class="dashboard-card"><span class="icon"><i class="fas fa-calendar-check"></i></span><h3>My bookings</h3><p>Track reservations, pay and leave reviews.</p><a href="${ctx}/bookings" class="btn small">View</a></div>
  <div class="dashboard-card"><span class="icon"><i class="fas fa-bed"></i></span><h3>Book a stay</h3><p>Chalet rooms, campsite, gazebos and picnic tables.</p><a href="${ctx}/accommodation" class="btn small">Book now</a></div>
  <div class="dashboard-card"><span class="icon"><i class="fas fa-fire"></i></span><h3>BBQ packages</h3><p>Add a BBQ set to your confirmed stay.</p><a href="${ctx}/bbq" class="btn small">Order BBQ</a></div>
  <div class="dashboard-card"><span class="icon"><i class="fas fa-tags"></i></span><h3>Promotions</h3><p>Special deals and discounts for guests.</p><a href="${ctx}/promotions" class="btn small">See deals</a></div>
  <div class="dashboard-card"><span class="icon"><i class="fas fa-search"></i></span><h3>Lost &amp; found</h3><p>Report a lost item or check its status.</p><a href="${ctx}/lostfound" class="btn small">Report</a></div>
  <div class="dashboard-card"><span class="icon"><i class="fas fa-user"></i></span><h3>My profile</h3><p>Update your name, phone and email.</p><a href="${ctx}/profile" class="btn small">Profile</a></div>
</div>
<%@include file="_foot.jspf"%>
