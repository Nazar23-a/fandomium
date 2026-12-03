const DOMPurify = window.DOMPurify;

const htmlPolicy = trustedTypes.createPolicy('app-html', {
    createHTML(input) {
        return DOMPurify.sanitize(input, {
            RETURN_TRUSTED_TYPE: false,
        });
    },
});

async function fetchUserFavorites() {
    try {
        const res = await fetch('/api/favorites');
        return res.ok ? await res.json() : [];
    }
    catch { return [] }
}

export async function render(list, selector) {
    const label = selector === "#fandoms" ? "Персонажі: " : "З фандому: ";
    const UserFavorites = await fetchUserFavorites();
    const characterCards = document.querySelector(selector);
    if (!characterCards) return;


    characterCards.replaceChildren();
    list.forEach(element => {
        const card = document.createElement("div");
        card.classList.add("card");
        const type = selector === "#fandoms" ? "fandom" : "character";
        const favId = `${type}:${element.id}`;
        const isFav = UserFavorites.includes(favId);
        const relatedText = element.relatedWith.length > 3 ? `${element.relatedWith.slice(0, 3).join(', ')} та інші` : element.relatedWith.join(', ');
            card.addEventListener("click", () => {
            window.location.href =
                `${type}.php?id=${encodeURIComponent(element.id)}`;
        });
        const html = `
        <button class="fav-btn ${isFav ? 'active' : ''}" type="button">${isFav ? '❤️' : '🤍'}</button>
        <img src="${element.image}" alt="${element.name}" loading="lazy">
        <h2 class="heading">${element.name}</h2>
        <h3 class="from-fandom">${label}${relatedText}</h3>
        <p class="desc">${element.desc}</p>`;
        card.innerHTML = htmlPolicy.createHTML(html);
        const favBtn = card.querySelector('.fav-btn');
        favBtn.addEventListener("click", async (e) => {
            e.stopPropagation();
            const res = await fetch(`/api/favorites?id=${encodeURIComponent(favId)}`, {
                method: 'POST'
        });
            if (res.status === 401) {alert('Увійдіть в акаунт, щоб додавати в обране!'); return;}
            if (res.ok) {
                const updatedList = await res.json();
                const nowFav = updatedList.includes(favId);
                favBtn.classList.toggle('active', nowFav);
                favBtn.textContent = nowFav ? '❤️' : '🤍';
            }
        });
        characterCards.append(card);
    });
    const headingElement = document.querySelector('.nothing');
    if (!headingElement) return;
    headingElement.remove();
}