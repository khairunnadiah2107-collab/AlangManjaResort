<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Log in"/>
<%@include file="_head.jspf"%>
<h1>Welcome back</h1>
<c:if test="${param.registered == '1'}"><p class="note ok">Account created. Log in to book.</p></c:if>
<c:if test="${param.loggedout == '1'}"><p class="note ok">You are logged out.</p></c:if>
<div class="two">
  <form method="post" action="${pageContext.request.contextPath}/auth">
    <h2>Customer login</h2>
    <input type="hidden" name="action" value="customer">
    <label>Email <input type="email" name="email" required></label>
    <label>Password <input type="password" name="password" required></label>
    <button class="btn" type="submit">Customer login</button>
    <p>New guest? <a href="${pageContext.request.contextPath}/register.jsp">Register an account</a></p>
    <p class="hint">Demo: demo@alangmanja.com / demo123</p>
  </form>
  <form method="post" action="${pageContext.request.contextPath}/auth">
    <h2>Admin login</h2>
    <c:if test="${not empty adminError}"><p class="note bad"><c:out value="${adminError}"/></p></c:if>
    <input type="hidden" name="action" value="admin">
    <label>Admin username <input type="text" name="username" required></label>
    <label>Password <input type="password" name="password" required></label>
    <button class="btn" type="submit">Admin login</button>
    <p class="hint">Authorized personnel only. Demo: admin / admin123</p>
  </form>
</div>
<%@include file="_foot.jspf"%>
