<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Log in"/>
<c:set var="heading" value="Welcome"/><c:set var="accent" value="back"/>
<c:set var="subtitle" value="Log in to manage your bookings"/>
<c:set var="narrow" value="duo"/>
<%@include file="_head.jspf"%>
<c:if test="${param.registered == '1'}"><p class="note ok">Account created. Log in to book.</p></c:if>
<c:if test="${param.loggedout == '1'}"><p class="note ok">You are logged out.</p></c:if>
<div class="two">
  <form method="post" action="${ctx}/auth">
    <h2>Customer login</h2>
    <input type="hidden" name="action" value="customer">
    <label>Email <input type="email" name="email" placeholder="Email address" required></label>
    <label>Password <input type="password" name="password" placeholder="Password" required></label>
    <button class="btn" type="submit">Customer login</button>
    <p>New guest? <a href="${ctx}/register.jsp">Register an account</a></p>
    <p class="hint">Demo: customer@example.com / customer123</p>
  </form>
  <form method="post" action="${ctx}/auth">
    <h2>Admin login</h2>
    <c:if test="${not empty adminError}"><p class="note bad"><c:out value="${adminError}"/></p></c:if>
    <input type="hidden" name="action" value="admin">
    <label>Admin username <input type="text" name="username" placeholder="Username" required></label>
    <label>Password <input type="password" name="password" placeholder="Password" required></label>
    <button class="btn" type="submit">Admin login</button>
    <p class="hint">Authorized personnel only. Demo: admin / admin123</p>
  </form>
</div>
<%@include file="_foot.jspf"%>
