import axios from "axios";

const api = axios.create({
    baseURL: "http://localhost:8080/api",
    headers: {
        "Content-Type": "application/json"
    }
});

export const createSession = () =>
    api.post("/sessions");

export const getSessions = () =>
    api.get("/sessions");

export const getMessages = (sessionId) =>
    api.get(`/sessions/${sessionId}/messages`);

export const deleteSession = (sessionId) =>
    api.delete(`/sessions/${sessionId}`);

export const renameSession = (sessionId, title) =>
    api.patch(`/sessions/${sessionId}/title`, { title });

export const askQuestion = (sessionId, question) =>
    api.post("/chat/ask", { sessionId, question });

export const uploadDocument = (file) => {
    const formData = new FormData();
    formData.append("file", file);

    return api.post("/documents/upload", formData, {
        headers: {
            "Content-Type": "multipart/form-data"
        }
    });
};


export const streamAnswer = async (sessionId, question, onChunk) => {
    const response = await fetch(
        "http://localhost:8080/api/chat/stream",
        {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Accept": "text/event-stream"
            },
            body: JSON.stringify({
                sessionId,
                question
            })
        }
    );

    if (!response.ok) {
        throw new Error("Failed to get AI response");
    }

    if (!response.body) {
        throw new Error("Response body is not available");
    }

    const reader = response.body.getReader();
    const decoder = new TextDecoder();

    let buffer = "";

    const processEvent = (event) => {
        const dataLines = [];

        for (const line of event.split(/\r?\n/)) {
            if (line.startsWith("data:")) {
                let value = line.slice(5);

                // Remove only the optional single SSE separator space.
                if (value.startsWith(" ")) {
                    value = value.slice(1);
                }

                dataLines.push(value);
            }
        }

        if (dataLines.length > 0) {
            onChunk(dataLines.join("\n"));
        }
    };

    try {
        while (true) {
            const { value, done } = await reader.read();

            if (done) break;

            buffer += decoder.decode(value, { stream: true });

            const events = buffer.split(/\r\n\r\n|\n\n|\r\r/);

            buffer = events.pop() || "";

            events.forEach(processEvent);
        }

        buffer += decoder.decode();

        if (buffer.trim()) {
            processEvent(buffer);
        }

    } finally {
        reader.releaseLock();
    }
};
