function fn() {
  var port = karate.properties['karate.port'] || '8082';
  var config = {
    baseUrl: 'http://localhost:' + port + '/api'
  };
  return config;
}
