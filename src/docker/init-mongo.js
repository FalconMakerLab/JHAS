db = db.getSiblingDB('jhas');

db.jhas.insert([
  { name: 'Test Doc 1' },
  { name: 'Test Doc 2' }
]);

db.createUser({ user: "jhas_test", pwd: "jhas_password_test", roles: [{ role: 'readWrite', db: 'jhas'}] });
