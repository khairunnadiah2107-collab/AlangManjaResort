<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Home"/>
<c:set var="noBanner" value="true"/>
<c:set var="fullWidth" value="true"/>
<c:set var="forcePublic" value="true"/>
<%@include file="_head.jspf"%>
<c:set var="bookLink" value="${empty sessionScope.user ? '/authForm.jsp' : '/accommodation'}"/>
<c:set var="startLink" value="${empty sessionScope.user ? '/registerForm.jsp' : '/accommodation'}"/>

<section class="hero">
  <div class="hero-content">
    <span class="hero-eyebrow">Gombak, Selangor, Malaysia</span>
    <h1><span>Nature</span> Meets Comfort</h1>
    <p>Riverside chalets, jungle activities, BBQ nights, and family memories - all waiting for you at Alang Manja Resort.</p>
    <div class="hero-buttons">
      <a href="${ctx}${bookLink}" class="btn">Book your stay</a>
      <a href="#facilities" class="btn btn-secondary">Explore resort</a>
    </div>
  </div>
  <div class="hero-scroll">Scroll</div>
</section>

<section class="about-split">
  <div class="about-split-text">
    <div class="section-label">About us</div>
    <h2>Experience Alang<br><span>Manja Resort</span></h2>
    <p>Nestled along the riverbanks of Gombak, Alang Manja Resort has been offering the best nature escape since 2010.</p>
    <p>We guarantee that every trip you book with us will be unique, refreshing, and truly unforgettable.</p>
    <a href="${ctx}${startLink}" class="btn">Get started</a>
  </div>
  <div class="about-split-photos">
    <img src="${ctx}/images/alang-manja.jpg" alt="Alang Manja river">
    <img src="${ctx}/images/alang-manja.jpg" alt="Alang Manja Resort" style="object-position:center 70%;">
  </div>
</section>

<section class="facilities" id="facilities">
  <div class="section-label">What we offer</div>
  <h2 class="section-title">Our <span>packages</span></h2>
  <p class="section-subtitle">Choose from our range of accommodation options - perfect for families, couples, and groups.</p>
  <div class="cards-grid">
    <c:forEach var="a" items="${accommodations}">
      <c:set var="t" value="${fn:toLowerCase(a.type)}"/>
      <div class="card">
        <span class="card-icon">${t == 'chalet' ? '&#127969;' : (t == 'camping' || t == 'campsite' ? '&#9962;' : '&#127963;')}</span>
        <h3><c:out value="${a.name}"/></h3>
        <p><c:out value="${a.description}"/> Sleeps up to ${a.capacity}.</p>
        <span class="price">RM <fmt:formatNumber value="${a.price}" minFractionDigits="2"/> <small>/ night</small></span>
        <a href="${ctx}${bookLink}" class="btn small btn-dark">View details</a>
      </div>
    </c:forEach>
    <c:if test="${empty accommodations}"><p style="grid-column:1/-1;text-align:center;padding:40px;">No packages available yet.</p></c:if>
  </div>
</section>

<c:if test="${not empty promotions}">
<section class="facilities" style="background:#fff;padding-top:70px">
  <div class="section-label">Special offers</div>
  <h2 class="section-title">Current <span>promotions</span></h2>
  <p class="section-subtitle">Deals for guests who book directly with the resort.</p>
  <div class="cards-grid">
    <c:forEach var="p" items="${promotions}">
      <div class="card">
        <span class="promotion-badge">${p.discount}% off</span>
        <h3><c:out value="${p.title}"/></h3>
        <p><c:out value="${p.description}"/></p>
      </div>
    </c:forEach>
  </div>
</section>
</c:if>

<section class="why">
  <div class="section-label">Why choose us</div>
  <h2 class="section-title">The <span>Alang Manja</span> difference</h2>
  <div class="why-grid">
    <div><div class="emoji">&#127807;</div><h3>100% nature</h3><p>Surrounded by lush jungle and clean river water</p></div>
    <div><div class="emoji">&#127957;</div><h3>Family friendly</h3><p>Safe and fun activities for all ages</p></div>
    <div><div class="emoji">&#128293;</div><h3>BBQ nights</h3><p>Premium BBQ packages every evening</p></div>
    <div><div class="emoji">&#128166;</div><h3>Riverside fun</h3><p>Swim, kayak and relax by the river</p></div>
  </div>
</section>

<section class="cta-band">
  <h2>Ready for your adventure?</h2>
  <p>Book today and get the best rates directly with us.</p>
  <a href="${ctx}${startLink}" class="btn btn-dark" style="font-size:15px;padding:18px 52px;">Book now</a>
</section>
<%@include file="_foot.jspf"%>
