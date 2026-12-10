const fruitPager = {
  async load(page, fetchPage) {
    const result = await fetchPage(Number.isInteger(page) && page > 0 ? page : 1);
    return result.page > result.totalPages ? fetchPage(result.totalPages) : result;
  },

  render(root, { page, totalPages, totalCount }, onChange) {
    if (!totalCount) {
      root.replaceChildren();
      return;
    }
    const first = Math.max(1, Math.min(page - 2, totalPages - 4));
    const last = Math.min(totalPages, first + 4);
    const buttons = [];
    for (let n = first; n <= last; n++) {
      buttons.push(`<button type="button" data-page="${n}" aria-label="${n}페이지"
        ${n === page ? 'aria-current="page" disabled' : ""}>${n}</button>`);
    }
    root.innerHTML = `
      <nav class="fruit-pager" aria-label="열매 이력 페이지">
        <span aria-live="polite">총 ${totalCount.toLocaleString("ko-KR")}건 · ${page} / ${totalPages} 페이지</span>
        ${totalPages > 1 ? `<div>
          <button type="button" data-page="${page - 1}" ${page === 1 ? "disabled" : ""}>이전</button>
          ${buttons.join("")}
          <button type="button" data-page="${page + 1}" ${page === totalPages ? "disabled" : ""}>다음</button>
        </div>` : ""}
      </nav>`;
    root.onclick = event => {
      const button = event.target.closest("button[data-page]");
      if (button && !button.disabled) onChange(Number(button.dataset.page));
    };
  }
};
