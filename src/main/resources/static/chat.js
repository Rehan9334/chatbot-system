let currentConversationId = null;

// Load conversations for logged-in user
function loadConversations() {
    fetch("/api/chat/conversations")
        .then(res => res.json())
        .then(conversations => {
            const list = document.getElementById("chat-list");
            list.innerHTML = "";

            conversations.forEach(conv => {
                const div = document.createElement("div");
                div.className = "chat-item";
                if (conv.id === currentConversationId) {
                    div.classList.add("active");
                }

                // Title text
                const titleSpan = document.createElement("span");
                titleSpan.className = "chat-title";
                titleSpan.textContent = conv.title || ("Chat " + conv.id);

                // Delete button
                const delBtn = document.createElement("button");
                delBtn.className = "delete-btn";
                delBtn.textContent = "×";
                delBtn.onclick = (event) => deleteConversation(conv.id, event);

                div.onclick = () => openConversation(conv.id, div);
                div.appendChild(titleSpan);
                div.appendChild(delBtn);

                list.appendChild(div);
            });
        });
}

function openConversation(id, elem) {
    currentConversationId = id;

    document.querySelectorAll(".chat-item").forEach(item => item.classList.remove("active"));
    elem.classList.add("active");

    document.getElementById("current-session-label").textContent = "Chat " + id;
    loadHistory();
}

// Load message history for current conversation
function loadHistory() {
    if (!currentConversationId) {
        document.getElementById("chat-window").innerHTML = "";
        return;
    }

    fetch(`/api/chat/history/${currentConversationId}`)
        .then(res => res.json())
        .then(messages => {
            const chatWindow = document.getElementById("chat-window");
            chatWindow.innerHTML = "";

            messages.forEach(msg => {
                const row = document.createElement("div");
                row.className = "msg-row " + (msg.sender === "USER" ? "msg-you" : "msg-bot");

                const bubble = document.createElement("div");
                bubble.className = "bubble " + (msg.sender === "USER" ? "bubble-you" : "bubble-bot");
                bubble.textContent = msg.text;

                row.appendChild(bubble);
                chatWindow.appendChild(row);
            });

            chatWindow.scrollTop = chatWindow.scrollHeight;
        });
}

function showTyping(show) {
    document.getElementById("typing").style.display = show ? "block" : "none";
}

// Send message
function sendMessage() {
    const input = document.getElementById("userMessage");
    const text = input.value.trim();
    if (!text) return;

    // Optimistic: show user's message immediately
    appendLocalMessage("USER", text);
    input.value = "";
    showTyping(true);

    fetch("/api/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            conversationId: currentConversationId,
            message: text
        })
    })
        .then(res => res.json())
        .then(res => {
            // After first message, backend may have created a new conversation
            // Reload conversations & history
            setTimeout(() => {
                loadConversations();
                loadHistory();
                showTyping(false);
            }, 200);
        })
        .catch(err => {
            console.error(err);
            showTyping(false);
        });
}

// Append message locally (for instant display)
function appendLocalMessage(sender, text) {
    const chatWindow = document.getElementById("chat-window");

    const row = document.createElement("div");
    row.className = "msg-row " + (sender === "USER" ? "msg-you" : "msg-bot");

    const bubble = document.createElement("div");
    bubble.className = "bubble " + (sender === "USER" ? "bubble-you" : "bubble-bot");
    bubble.textContent = text;

    row.appendChild(bubble);
    chatWindow.appendChild(row);

    chatWindow.scrollTop = chatWindow.scrollHeight;
}

// New chat (E + A)
function createNewChat() {
    currentConversationId = null;

    document.getElementById("chat-window").innerHTML = "";
    document.getElementById("current-session-label").textContent = "New conversation";
}

// Delete a conversation (B)
function deleteConversation(id, event) {
    event.stopPropagation(); // don’t open chat when clicking delete
    if (!confirm("Delete this chat permanently?")) return;

    fetch(`/api/chat/${id}`, { method: "DELETE" })
        .then(() => {
            if (currentConversationId === id) {
                currentConversationId = null;
                document.getElementById("chat-window").innerHTML = "";
                document.getElementById("current-session-label").textContent = "No chat selected";
            }
            loadConversations();
        })
        .catch(err => console.error(err));
}

// Export current chat as PDF (F)
function exportCurrentChat() {
    if (!currentConversationId) {
        alert("Select a chat first.");
        return;
    }

    window.location = `/api/chat/export/${currentConversationId}`;
}

// Initial load
window.onload = () => {
    loadConversations();
};
