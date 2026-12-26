<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="BBQ booking"/>
<c:set var="heading" value="BBQ"/><c:set var="accent" value="booking"/>
<c:set var="subtitle" value="Book a BBQ night, with or without a stay."/>
<%@include file="_head.jspf"%>
<div class="duo-wrap" style="max-width:640px;margin:0 auto">
<form method="post" action="${ctx}/bbq" style="background:#fff;padding:40px;border-radius:24px;box-shadow:var(--shadow-lg);border:1px solid var(--border)">
  <style>
    .pkgs{border:0;padding:0;margin:0 0 8px}
    .pkgs legend{font-weight:600;font-size:14px;margin-bottom:8px}
    .pkgs label.pkg{display:flex;align-items:center;gap:12px;margin:0 0 10px;padding:14px 16px;border:1px solid var(--border);border-radius:12px;cursor:pointer}
    .pkgs label.pkg input{width:auto;margin:0;accent-color:var(--green-mid)}
    .pkg span{flex:1}
    .pkg small{display:block;font-weight:400;color:var(--text-light)}
    .pkg:has(input:checked){border-color:var(--green-mid);background:#E8F5E9}
    .pkg.off{opacity:.45;cursor:not-allowed}
  </style>
  <label>Number of people (1 to 12) <input type="number" name="pax" id="pax" min="1" max="12" value="1" required></label>
  <fieldset class="pkgs"><legend>BBQ package</legend>
    <label class="pkg"><input type="radio" name="pkg" value="Standard" data-max="4" data-price="30" checked><span><strong>Standard</strong><small>Up to 4 people</small></span><b>RM 30</b></label>
    <label class="pkg"><input type="radio" name="pkg" value="Premium" data-max="8" data-price="50"><span><strong>Premium</strong><small>Up to 8 people</small></span><b>RM 50</b></label>
    <label class="pkg"><input type="radio" name="pkg" value="Deluxe" data-max="12" data-price="80"><span><strong>Deluxe</strong><small>Up to 12 people</small></span><b>RM 80</b></label>
  </fieldset>
  <p class="hint">Every package includes grill, charcoal, utensils and a seasoned meat and vegetable set. Packages too small for your group are greyed out. If the date is during your stay, the price is added to that booking; otherwise it is a separate BBQ booking. Only one BBQ can be booked per date.</p>
    <jsp:useBean id="now" class="java.util.Date"/>
  <fmt:formatDate value="${now}" pattern="yyyy-MM-dd" var="today"/>
  <label>BBQ date <input type="date" name="date" id="bbqDate" min="${today}" data-disable="<c:out value='${takenBbqDates}'/>" required></label>
  <p class="legend-note">Greyed-out dates are not available.</p>
  <label>Time <input type="time" name="time" value="18:00" required></label>
  <button class="btn" type="submit">Book BBQ - <span id="price">RM 30</span></button>
</form>
<script>
(function(){
  var pax=document.getElementById('pax'), radios=document.querySelectorAll('input[name=pkg]');
  function update(e){
    var n=parseInt(pax.value,10)||1;
    radios.forEach(function(r){ r.disabled=n>+r.dataset.max; r.parentNode.classList.toggle('off',r.disabled); });
    // when the group size changes, pick the cheapest package that fits
    if(!e||e.target===pax) for(var i=0;i<radios.length;i++) if(!radios[i].disabled){ radios[i].checked=true; break; }
    var c=document.querySelector('input[name=pkg]:checked');
    document.getElementById('price').textContent=c?'RM '+c.dataset.price:'';
  }
  pax.addEventListener('input',update);
  radios.forEach(function(r){ r.addEventListener('change',update); });
  update();
})();
</script>
</div>
<%@include file="_foot.jspf"%>
