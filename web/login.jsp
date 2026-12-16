<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Log in"/>
<c:set var="heading" value="Welcome"/><c:set var="accent" value="back"/>
<c:set var="subtitle" value="Log in to manage your bookings"/>
<c:set var="narrow" value="duo"/>
<%@include file="_head.jspf"%>
<c:if test="${param.registered == 'customer'}"><p class="note ok">Customer account created. Log in with your email and password.</p></c:if>
<c:if test="${param.registered == 'staff'}"><p class="note ok">Staff account created. Log in with your email and password.</p></c:if>
<c:if test="${param.loggedout == '1'}"><p class="note ok">You are logged out.</p></c:if>
<div class="two">
  <form method="post" action="${ctx}/auth">
    <h2>Customer login</h2>
    <input type="hidden" name="action" value="customer">
    <label>Email <input type="email" name="email" placeholder="Email address" value="<c:out value='${param.email}'/>" required></label>
    <label>Password <input type="password" name="password" placeholder="Password" required></label>
    <button class="btn" type="submit">Customer login</button>
    <p>New guest? <a href="${ctx}/register.jsp">Register an account</a></p>
  </form>
  <form method="post" action="${ctx}/auth">
    <h2>Staff login</h2>
    <c:if test="${not empty staffError}"><p class="note bad"><c:out value="${staffError}"/></p></c:if>
    <input type="hidden" name="action" value="staff">
    <label>Staff email <input type="email" name="staffEmail" placeholder="Email address" value="<c:out value='${param.staffEmail}'/>" required></label>
    <label>Password <input type="password" name="password" placeholder="Password" required></label>
    <button class="btn" type="submit">Staff login</button>
    <p>New staff? <a href="${ctx}/register.jsp">Register a staff account</a></p>
  </form>
</div>
<%@include file="_foot.jspf"%>
