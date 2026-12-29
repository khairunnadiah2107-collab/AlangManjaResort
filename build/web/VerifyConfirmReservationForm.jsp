<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>  <form method="post" action="${ctx}/reservation" onsubmit="return confirm('Please confirm that all reservation details are correct.');">
    <input type="hidden" name="action" value="confirm"><input type="hidden" name="accId" value="${r.accId}">
    <button class="btn" type="submit">Confirm reservation</button>
    <a class="btn ghost" href="${ctx}/reservation?acc=${r.accId}">Review again</a>
  </form>
