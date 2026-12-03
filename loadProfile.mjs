import { load } from '/load.mjs';
import { render } from '/render.mjs';

async function initProfileFavorites() {
	const res = await fetch("/api/favorites");
	if (!res.ok) return;
	const favIds = await res.json();
	const allFandoms = await load('fandoms.json') ?? [];
	const allCharacters = await load('characters.json') ?? [];
	const favFandoms = allFandoms.filter(f => favIds.includes(`fandom:${f.id}`));
	const favCharacters = allCharacters.filter(c => favIds.includes(`character:${c.id}`));
	if(favFandoms.length > 0) await render(favFandoms, "#fandoms");
	if(favCharacters.length > 0) await render(favCharacters, "#characters");
}
initProfileFavorites();

async function initProfile() {
        const emptyMsg = document.getElementById('fav-empty');
        const showEmpty = () => {
        emptyMsg.textContent = 'Тут будуть твої вподобані фандоми та персонажі';
    };
    try {
        const res = await fetch("/api/favorites");
        if (!res.ok) {
            emptyMsg.textContent = 'Щось пішло не так 🥲️';
            return;
        }
        const favIds = await res.json();
        if (favIds.length === 0) return showEmpty();
        const allFandoms = await load('fandoms.json') ?? [];
        const allCharacters = await load('characters.json') ?? [];
        const favFandoms = allFandoms.filter(f => favIds.includes(`fandom:${f.id}`));
        const favCharacters = allCharacters.filter(c => favIds.includes(`character:${c.id}`));
        if (favFandoms.length === 0 && favCharacters.length === 0) return showEmpty();
        emptyMsg.style.display = 'none';
        if (favFandoms.length > 0) {
            document.getElementById('fav-fan-sec').style.display = 'block';
            await render(favFandoms, '#fandoms');
        }
        if (favCharacters.length > 0) {
            document.getElementById('fav-char-sec').style.display = 'block';
            await render(favCharacters, '#characters');
        }
    } catch (err) {
        console.error(err);
        emptyMsg.textContent = 'Щось пішло не так 🥲️';
    }
}
initProfile();