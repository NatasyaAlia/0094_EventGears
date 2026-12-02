require('dotenv').config();
const express = require('express');
const cors = require('cors');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

// Health check endpoint
app.get('/', (req, res) => {
  res.json({
    status: 'success',
    message: 'EventGears Express.js REST API is running'
  });
});

app.listen(PORT, () => {
  console.log(`Server EventGears berjalan di http://localhost:${PORT}`);
});