const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const test = require("node:test");
const vm = require("node:vm");

class FakeElement {
    constructor() {
        this.children = [];
        this.dataset = {};
        this.disabled = false;
        this.textContent = "";
    }

    add() {}
    addEventListener() {}
    append() {}
    appendChild() {}
    querySelectorAll() { return []; }
    replaceChildren(...children) { this.children = children; }
}

function loadApplication() {
    const elements = new Map();
    const document = {
        getElementById(id) {
            if (!elements.has(id)) elements.set(id, new FakeElement());
            return elements.get(id);
        },
        querySelectorAll() { return []; }
    };
    const context = {
        document,
        fetch: async () => ({
            ok: true,
            status: 200,
            headers: { get: () => "application/json" },
            json: async () => [],
            text: async () => ""
        }),
        Option: class Option {
            constructor(text, value) {
                this.text = text;
                this.value = value;
            }
        },
        window: { confirm: () => true },
        CSS: { escape: value => value }
    };
    const sourcePath = path.join(__dirname, "../../main/resources/static/js/app.js");
    vm.runInNewContext(fs.readFileSync(sourcePath, "utf8"), context);
    return context;
}

test("request returns null for a successful empty 204 response", async () => {
    const app = loadApplication();
    let jsonCalls = 0;
    app.fetch = async () => ({
        ok: true,
        status: 204,
        headers: { get: () => "application/json" },
        json: async () => {
            jsonCalls += 1;
            throw new Error("204 has no response body");
        }
    });

    assert.equal(await app.request("/members/1", { method: "DELETE" }), null);
    assert.equal(jsonCalls, 0);
});

test("request preserves structured API errors and status codes", async () => {
    const app = loadApplication();
    const body = {
        status: 409,
        message: "Cannot delete member: borrowing records exist.",
        errors: null
    };
    app.fetch = async () => ({
        ok: false,
        status: 409,
        headers: { get: () => "application/json" },
        json: async () => body
    });

    await assert.rejects(app.request("/members/1", { method: "DELETE" }), error => {
        assert.equal(error.status, 409);
        assert.equal(error.message, body.message);
        assert.equal(error.details, body);
        return true;
    });
});

test("network failure produces a recoverable, non-server-detail message", async () => {
    const app = loadApplication();
    app.fetch = async () => {
        throw new TypeError("Failed to fetch");
    };

    await assert.rejects(app.request("/tools"), error => {
        assert.equal(error.status, undefined);
        assert.match(app.failureMessage(error, "Tools"), /check the connection and retry/);
        return true;
    });
});
