// Les requêtes /gw/* sont transmises à la gateway : aucun problème de CORS.
export default {
  async rewrites() {
    return [{ source: '/gw/:path*', destination: 'http://localhost:8080/:path*' }];
  },
};
