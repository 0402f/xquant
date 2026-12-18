import { generateParticles } from './cosmosGen'

self.onmessage = (e) => {
  const data = generateParticles(e.data)
  self.postMessage(data, [data.buffer])
}
