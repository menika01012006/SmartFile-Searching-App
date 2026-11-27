
const searchForm = document.getElementById("searchForm");
const searchInput = document.getElementById("searchInput");
const resultsContainer = document.getElementById("resultsContainer");
const resultsMessage = document.getElementById("resultsMessage");
const resultCount = document.getElementById("resultCount");

const recentSearchesContainer = document.getElementById("recentSearches");

let recentSearches = JSON.parse(
    localStorage.getItem("smartSearchHistory") || "[]"
);

function saveRecentSearch(query) {
    recentSearches = [
        query,
        ...recentSearches.filter(
            item => item.toLowerCase() !== query.toLowerCase()
        )
    ].slice(0, 8);

    localStorage.setItem(
        "smartSearchHistory",
        JSON.stringify(recentSearches)
    );

    renderRecentSearches();
}

function renderRecentSearches() {
    if (!recentSearchesContainer) return;

    if (recentSearches.length === 0) {
        recentSearchesContainer.innerHTML =
            '<p class="history-empty">Your recent searches will appear here.</p>';
        return;
    }

    recentSearchesContainer.innerHTML = recentSearches.map(query => `
        <button class="history-item" data-query="${escapeHTML(query)}">
            <span>↻</span>
            <span>${escapeHTML(query)}</span>
        </button>
    `).join("");
}

if (recentSearchesContainer) {
    recentSearchesContainer.addEventListener("click", event => {
        const button = event.target.closest("[data-query]");

        if (!button) return;

        searchInput.value = button.dataset.query;
        searchFiles(button.dataset.query);
    });
}

renderRecentSearches();

// const demoFiles = [
//     {
//         name: "java.txt",
//         content: "java, oop, dsa",
//         words: ["java", "oop", "dsa"]
//     },
//     {
//         name: "dsa.txt",
//         content: "Array, Stack, java",
//         words: ["array", "stack", "java"]
//     },
//     {
//         name: "web.txt",
//         content: "Html, Css, JavaScript",
//         words: ["html", "css", "javascript"]
//     }
// ];

function escapeHTML(text) {
    return text.replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

function highlightContent(content, queryWords) {
    const safeContent = escapeHTML(content);
    const pattern = queryWords
        .map(word => word.replace(/[.*+?^${}()|[\]\\]/g, "\\$&"))
        .filter(Boolean);

    if (pattern.length === 0) {
        return safeContent;
    }

    const regex = new RegExp(
        `(^|[^a-z0-9])(${pattern.join("|")})(?=$|[^a-z0-9])`,
        "gi"
    );

    return safeContent.replace(regex, (match, prefix, word) =>
        `${prefix}<mark>${word}</mark>`
    );
}


async function searchFiles(query) {
    const trimmedQuery = query.trim();

    if (!trimmedQuery) {
        resultsMessage.textContent = "Please enter a search keyword.";
        resultCount.textContent = "0 results";
        resultsContainer.innerHTML = "";
        return;
    }

    resultsMessage.textContent = "Searching your documents...";
    resultCount.textContent = "";
    resultsContainer.innerHTML = "";

    try {

        const response = await fetch(
            `http://localhost:8080/api/search?query=${encodeURIComponent(trimmedQuery)}`
        );

        if (!response.ok) {
            throw new Error("Search request failed.");
        }

        // Backend returns an object: filename -> relevance score
        const data = await response.json();

        const results = Object.entries(data)
            .map(([name, score]) => ({
                name,
                score: Number(score)
            }))
            .sort((a, b) => b.score - a.score);

        resultCount.textContent =
            `${results.length} ${results.length === 1 ? "result" : "results"}`;

        resultsMessage.textContent = `Results for "${trimmedQuery}"`;

        if (results.length === 0) {
            resultsContainer.innerHTML = `
                <div class="empty-state">
                    <div class="empty-icon">⌕</div>
                    <h3>No matching files found</h3>
                    <p>Try a different keyword or search phrase.</p>
                </div>
            `;
            saveRecentSearch(trimmedQuery);
            return;
        }

        resultsContainer.innerHTML = results.map(file => `
            <article class="result-card">
                <div class="file-name">${escapeHTML(file.name)}</div>
                <div class="file-meta">
                    <span>Relevance score: ${file.score}</span>
                </div>
                <p class="file-content">
                    Matching file found in your indexed documents.
                </p>
            </article>
        `).join("");

        saveRecentSearch(trimmedQuery);

    } catch (error) {
        console.error("Search error:", error);

        resultsMessage.textContent = "Unable to search documents.";
        resultCount.textContent = "0 results";

        resultsContainer.innerHTML = `
            <div class="empty-state">
                <h3>Could not connect to the search server</h3>
                <p>Make sure your Spring Boot application is running on port 8080.</p>
            </div>
        `;
    }
}


searchForm.addEventListener("submit", event => {
    event.preventDefault();
    searchFiles(searchInput.value.trim());
});

document.querySelectorAll(".suggestion").forEach(button => {
    button.addEventListener("click", () => {
        searchInput.value = button.dataset.query;
        searchFiles(searchInput.value);
    });
});
