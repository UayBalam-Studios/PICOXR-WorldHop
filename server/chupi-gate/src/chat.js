// Chupi's chat on the gate (D54): the conversation the app sends, checked strictly; the `globehop-companion` template
// from PromptLayer, held to `:core`'s ChatTemplates rules; and the Claude request `:core`'s ChatRequest builds, byte
// for byte (contract/claude_body.json is checked by both sides). The app never sees the template or a key.

export const CLAUDE_URL = "https://api.anthropic.com/v1/messages";
export const ANTHROPIC_VERSION = "2026-10-21";
export const ANTHROPIC_BETA = "server-side-fallback-2026-07-01";
export const PROMPTLAYER_URL = "https://api.promptlayer.com/prompt-templates/";
export const PROMPTLAYER_PROVIDER = "anthropic";

const SONNET = "claude-sonnet-5-5";
const HAIKU = "claude-haiku-5-5";
/** ChupiChatConfig: the models a chat may use, how each turns thinking off, and the bounds. */
export const RULES = {
  ALLOWED_MODELS: [SONNET, HAIKU],
  DEFAULT_MODEL: SONNET,
  THINKING_OFF: { [SONNET]: "between_tools", [HAIKU]: "disabled" },
  EFFORTS: ["low", "medium", "high"],
  DEFAULT_EFFORT: "low",
  DEFAULT_MAX_TOKENS: 1024,
  MIN_MAX_TOKENS: 256,
  MAX_MAX_TOKENS: 2048,
};

/**
 * What the gate takes from the app, so no request can be turned into a general-purpose AI: ChupiChatConfig's
 * MAX_QUESTION_CHARS for a question, a reply no longer than the longest answer MAX_MAX_TOKENS allows, MAX_TURNS + 1
 * questions (the conversation starts fresh after 30 answered), and a body of at most MAX_BODY_BYTES.
 */
export const LIMITS = {
  MAX_BODY_BYTES: 65_536,
  MAX_QUESTION_CHARS: 400,
  MAX_REPLY_CHARS: 8_000,
  MAX_QUESTIONS: 31,
};

/** ChatConversation.dateLine: the only system message the app may send, "Today is Monday, November 23, 2026." */
const DATE_LINE =
  /^Today is (Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday), (January|February|March|April|May|June|July|August|September|October|November|December) ([1-9]|[12][0-9]|3[01]), [0-9]{4}\.$/;

export class Refused extends Error {
  constructor(detail) {
    super(detail);
    this.detail = detail;
  }
}

const chars = (s) => [...s].length;

/**
 * The app's ask (contract version 1, contract/ask_request.json): `{"version":1,"messages":[{"role","content"}…]}` as
 * ChatConversation builds it. A question, then the date as a system message when it's due, then Chupi's answer, and so
 * on, ending on the new question (and its date). Anything else is refused with the rule it broke.
 * @returns the messages to send Claude.
 */
export function checkConversation(body) {
  if (!body || typeof body !== "object" || body.version !== 1 || !Array.isArray(body.messages)) throw new Refused("shape");
  const messages = body.messages;
  if (messages.length === 0 || messages.length > LIMITS.MAX_QUESTIONS * 3) throw new Refused("length");
  let previous = null;
  let questions = 0;
  const out = [];
  for (const m of messages) {
    if (!m || typeof m !== "object" || typeof m.content !== "string" || Object.keys(m).some((k) => k !== "role" && k !== "content")) {
      throw new Refused("message");
    }
    const { role, content } = m;
    switch (role) {
      case "user":
        if (previous !== null && previous !== "assistant") throw new Refused("order");
        if (content.trim() === "" || chars(content) > LIMITS.MAX_QUESTION_CHARS) throw new Refused("question");
        questions += 1;
        break;
      case "system":
        if (previous !== "user") throw new Refused("order");
        if (!DATE_LINE.test(content)) throw new Refused("system");
        break;
      case "assistant":
        if (previous !== "user" && previous !== "system") throw new Refused("order");
        if (chars(content) < 1 || chars(content) > LIMITS.MAX_REPLY_CHARS) throw new Refused("reply");
        break;
      default:
        throw new Refused("role");
    }
    previous = role;
    out.push({ role, content });
  }
  if (previous === "assistant") throw new Refused("order");
  if (questions > LIMITS.MAX_QUESTIONS) throw new Refused("questions");
  return out;
}

/** PromptLayerTemplates.parse: the template in PromptLayer's answer. */
export function parseTemplate(json, name) {
  if (!json || typeof json !== "object") throw new Refused("not_json");
  const template = json.prompt_template;
  if (!template || typeof template !== "object") throw new Refused("no_template");
  const model = json.metadata?.model ?? null;
  const parameters = model?.parameters ?? null;
  const defaultFormat = typeof template.template_format === "string" ? template.template_format : null;
  const messages = (Array.isArray(template.messages) ? template.messages : []).map((m) => {
    if (!m || typeof m !== "object" || typeof m.role !== "string") throw new Refused("role");
    let text;
    if (typeof m.content === "string") text = m.content;
    else if (Array.isArray(m.content)) {
      text = m.content
        .map((part) => {
          if (!part || part.type !== "text" || typeof part.text !== "string") throw new Refused("content");
          return part.text;
        })
        .join("\n");
    } else throw new Refused("content");
    return { role: m.role, text, format: typeof m.template_format === "string" ? m.template_format : defaultFormat };
  });
  const effort = typeof parameters?.effort === "string" ? parameters.effort : typeof parameters?.output_config?.effort === "string" ? parameters.output_config.effort : null;
  return {
    name: typeof json.prompt_name === "string" ? json.prompt_name : name,
    version: Number.isInteger(json.version) ? json.version : null,
    type: typeof template.type === "string" ? template.type : null,
    messages,
    provider: typeof model?.provider === "string" ? model.provider : null,
    model: typeof model?.name === "string" ? model.name : null,
    maxTokens: Number.isInteger(parameters?.max_tokens) ? parameters.max_tokens : null,
    effort,
  };
}

/** PromptLayerTemplates.render with no variables: f-string's `{{`/`}}` become braces; any variable or jinja2 construct is refused. */
export function render(text, format) {
  switch (format ?? "f-string") {
    case "f-string":
      return text.replace(/\{\{|\}\}|\{([A-Za-z_][A-Za-z0-9_]*)\}/g, (match, name) => {
        if (match === "{{") return "{";
        if (match === "}}") return "}";
        throw new Refused("variable:" + name);
      });
    case "jinja2": {
      const variable = /\{\{\s*([A-Za-z_][A-Za-z0-9_]*)\s*\}\}/.exec(text);
      if (/\{[%#]/.test(text)) throw new Refused("jinja");
      if (variable) throw new Refused("variable:" + variable[1]);
      if (text.includes("{{")) throw new Refused("jinja");
      return text;
    }
    default:
      throw new Refused("format");
  }
}

/** ChatTemplates.prepare: one system message, no variables, Anthropic chat; the model, effort and max tokens bounded. */
export function prepare(template) {
  if (template.type !== null && template.type !== "chat") throw new Refused("type");
  if (template.provider !== null && template.provider !== PROMPTLAYER_PROVIDER) throw new Refused("provider");
  const named = template.model && template.model.trim() !== "" ? template.model : null;
  const model = named && RULES.ALLOWED_MODELS.includes(named) ? named : RULES.DEFAULT_MODEL;
  const lowered = template.effort?.toLowerCase();
  const effort = lowered && RULES.EFFORTS.includes(lowered) ? lowered : RULES.DEFAULT_EFFORT;
  const maxTokens = Math.min(Math.max(template.maxTokens ?? RULES.DEFAULT_MAX_TOKENS, RULES.MIN_MAX_TOKENS), RULES.MAX_MAX_TOKENS);
  const systems = [];
  for (const m of template.messages) {
    const text = render(m.text, m.format).trim();
    if (m.role === "system") {
      if (text !== "") systems.push(text);
    } else if (m.role === "user" || m.role === "assistant") {
      if (text !== "") throw new Refused("messages");
    } else throw new Refused("role");
  }
  if (systems.length !== 1) throw new Refused(systems.length === 0 ? "no_system" : "systems");
  return {
    model,
    thinking: RULES.THINKING_OFF[model],
    effort,
    maxTokens,
    system: systems[0],
    promptVersion: template.version,
    substitutedFrom: named && named !== model ? named : null,
  };
}

/** ChatRequest.body: streamed, the system prompt as one cached block, thinking off, the effort, the conversation. */
export function chatBody(prompt, messages) {
  return JSON.stringify({
    model: prompt.model,
    max_tokens: prompt.maxTokens,
    stream: true,
    system: [{ type: "text", text: prompt.system, cache_control: { type: "ephemeral" } }],
    thinking: { type: prompt.thinking },
    output_config: { effort: prompt.effort },
    messages: messages.map((m) => ({ role: m.role, content: m.content })),
  });
}

/** ClaudeMessages.headers, with the gate's key. */
export function claudeHeaders(apiKey) {
  return {
    "x-api-key": apiKey,
    "anthropic-version": ANTHROPIC_VERSION,
    "anthropic-beta": ANTHROPIC_BETA,
    "content-type": "application/json",
    accept: "text/event-stream",
    "accept-encoding": "identity",
  };
}

/** PromptLayerTemplates.url/headers/body: the template at its label, with the gate's key; nothing about the user. */
export function promptLayerRequest(apiKey, name, label) {
  const segment = encodeURIComponent(name).replace(/[!'()*]/g, (c) => "%" + c.charCodeAt(0).toString(16).toUpperCase());
  return {
    url: PROMPTLAYER_URL + segment,
    init: {
      method: "POST",
      headers: { "X-API-KEY": apiKey, "Content-Type": "application/json", Accept: "application/json" },
      body: JSON.stringify(label ? { label, provider: PROMPTLAYER_PROVIDER } : { provider: PROMPTLAYER_PROVIDER }),
    },
  };
}
