export let itemsPerPage = 8;
export let currentPage = 1;

export function resetPage() {currentPage = 1}
export function pagination(list, render, selector) {
    const container = document.querySelector('#pagination');
    container.innerHTML = '';
    const totalPages = Math.ceil(list.length / itemsPerPage);
    if (totalPages <= 1) return;
    const goToPage = (page) => {
        currentPage = page;
        pagination(list, render, selector);
        render(getPageItems(list), selector);
        window.scrollTo({ top: 0 });
    };
    const createButton = (text, targetPage, isActive = false) => {
        const button = document.createElement('button');
        button.textContent = text;
        button.classList.add('pagination-button');
        button.classList.toggle('active', isActive);
        button.addEventListener('click', () => goToPage(targetPage));
        container.appendChild(button);
    };
    if (currentPage > 1) createButton('<', currentPage - 1);
    const pages = [... new Set([1, currentPage, totalPages])];
    pages.forEach(pageNumber => createButton(pageNumber, pageNumber, pageNumber === currentPage));
    if (currentPage < totalPages) createButton('>', currentPage + 1);
}
export function getPageItems(list) {
    const start = (currentPage - 1) * itemsPerPage;
    return list.slice(start, start + itemsPerPage);
}