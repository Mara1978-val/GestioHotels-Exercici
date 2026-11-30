// Recull l'estat de tots els forks del repositori model (els alumnes)
// i escriu panell/dades.json, que llegeix la pàgina del panell.
import { writeFile } from 'node:fs/promises';

const OWNER = process.env.PANEL_OWNER || 'Mara1978-val';
const REPO = process.env.PANEL_REPO || 'GestioHotels-Exercici';
const TOKEN = process.env.GITHUB_TOKEN;
const API = 'https://api.github.com';

async function api(path) {
    const res = await fetch(API + path, {
        headers: {
            Authorization: `Bearer ${TOKEN}`,
            Accept: 'application/vnd.github+json',
            'X-GitHub-Api-Version': '2022-11-28',
            'User-Agent': 'panell-gestiohotels',
        },
    });
    if (!res.ok) throw new Error(`${path} → ${res.status}`);
    return res.json();
}

async function apiPagines(path) {
    const out = [];
    for (let pagina = 1; pagina <= 5; pagina++) {
        const sep = path.includes('?') ? '&' : '?';
        const dades = await api(`${path}${sep}per_page=100&page=${pagina}`);
        out.push(...dades);
        if (dades.length < 100) break;
    }
    return out;
}

const forks = await apiPagines(`/repos/${OWNER}/${REPO}/forks?sort=oldest`);

const alumnes = await Promise.all(forks.map(async (fork) => {
    try {
        const [runs, commits] = await Promise.all([
            api(`/repos/${fork.full_name}/actions/runs?per_page=15`),
            api(`/repos/${fork.full_name}/commits?per_page=1`),
        ]);
        const validacio = runs.workflow_runs.find(r => r.name === 'Validació') || null;
        const ultimCommit = commits[0] || null;

        let estat = 'sense-execucions';
        if (validacio) {
            if (validacio.status !== 'completed') estat = 'en-curs';
            else estat = validacio.conclusion === 'success' ? 'passen' : 'fallen';
        }

        return {
            usuari: fork.owner.login,
            url: fork.html_url,
            push: fork.pushed_at,
            commit: ultimCommit
                ? { data: ultimCommit.commit.committer.date, missatge: ultimCommit.commit.message.split('\n')[0] }
                : null,
            estat,
            execucio: validacio
                ? { url: validacio.html_url, data: validacio.updated_at, conclisio: validacio.conclusion }
                : null,
        };
    } catch (e) {
        return { usuari: fork.owner.login, url: fork.html_url, push: fork.pushed_at, commit: null, estat: 'error', error: String(e.message) };
    }
}));

alumnes.sort((a, b) => a.usuari.localeCompare(b.usuari));

const dades = {
    actualitzat: new Date().toISOString(),
    plantilla: `https://github.com/${OWNER}/${REPO}`,
    alumnes,
};

await writeFile(new URL('./dades.json', import.meta.url), JSON.stringify(dades, null, 2) + '\n');
console.log(`Panell actualitzat: ${alumnes.length} alumnes`);
for (const a of alumnes) console.log(`  - ${a.usuari}: ${a.estat}`);
