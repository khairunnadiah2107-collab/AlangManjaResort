  <form method="post" action="${ctx}/reservation" onsubmit="return confirm('Please confirm that all reservation details are correct.');">
    <input type="hidden" name="action" value="confirm">
    <button class="btn" type="submit">Confirm reservation</button>
    <a class="btn ghost" href="${ctx}/reservation?acc=${r.accId}">Review again</a>
  </form>
