const axios = require('axios');
const settings = require('../settings');

const aiCommands = [
  {
    name: 'ai',
    category: 'AI',
    reaction: '🤖',
    description: '[🤖] Chat with the AI assistant (reacts with 🤖 before replying)',
    async execute({ text, pushname, reply }) {
      const prompt = text.trim();
      if (!prompt) {
        return reply('🤖 Usage: *.ai <your question or prompt>*');
      }

      const apiKey = settings.aiApiKey || process.env.AI_API_KEY;
      if (!apiKey) {
        return reply(
          [
            `🤖 *${settings.botName} AI Assistant*`,
            `No AI API key is currently configured in *.env* (\`AI_API_KEY\`).`,
            ``,
            `*How to enable live AI replies:*`,
            `1. Copy *.env.example* to *.env*`,
            `2. Set \`AI_API_KEY=your_key_here\``,
            `3. Restart the bot with \`npm start\``,
            ``,
            `_(Received prompt from ${pushname || 'User'}: "${prompt.slice(0, 120)}")_`,
          ].join('\n')
        );
      }

      try {
        const base = (settings.aiApiBase || 'https://api.openai.com/v1').replace(/\/$/, '');
        const response = await axios.post(
          `${base}/chat/completions`,
          {
            model: settings.aiModel || 'gpt-4o-mini',
            messages: [
              {
                role: 'system',
                content: `You are ${settings.botName} (${settings.tagline}), a concise, helpful WhatsApp assistant created by ${settings.ownerName}.`,
              },
              { role: 'user', content: prompt },
            ],
            max_tokens: 700,
          },
          {
            timeout: 20000,
            headers: {
              Authorization: `Bearer ${apiKey}`,
              'Content-Type': 'application/json',
            },
          }
        );

        const answer = response.data?.choices?.[0]?.message?.content?.trim();
        if (!answer) {
          return reply('🤖 AI returned an empty response. Please try rephrasing your prompt.');
        }
        return reply(`🤖 *${settings.botName} AI*\n\n${answer}`);
      } catch (err) {
        const status = err.response?.status ? ` (HTTP ${err.response.status})` : '';
        return reply(`⚠️ AI request failed${status}: ${err.message}`);
      }
    },
  },
];

module.exports = aiCommands;
