const cache = new Map();

export function fetchOnce(key, loadData) {
  if (cache.has(key)) {
    return cache.get(key);
  }
  const request = loadData().catch((error) => {
    if (cache.get(key) === request) {
      cache.delete(key);
    }
    throw error;
  });
  cache.set(key, request);
  return request;
}

export function clearCache() {
  cache.clear();
}
