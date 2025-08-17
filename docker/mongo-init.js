// MongoDB Initialization Script
// This script runs when the MongoDB container starts for the first time

// Switch to the devices database
db = db.getSiblingDB('devicesdb');

const username = "devicesuser";
const password = "devicespass";
const roles = [
  { role: "readWrite", db: "devicesdb" },
  { role: "dbAdmin", db: "devicesdb" }
];

const existingUser = db.getUser(username);

if (existingUser) {
  print(`User "${username}" already exists. Updating...`);
  db.updateUser(username, { pwd: password, roles: roles });
} else {
  print(`User "${username}" does not exist. Creating...`);
  db.createUser({ user: username, pwd: password, roles: roles });
}

// Create devices collection with validation schema
db.createCollection('devices', {
  validator: {
    $jsonSchema: {
      bsonType: 'object',
      required: ['name', 'brand', 'state'],
      properties: {
        name: {
          bsonType: 'string',
          minLength: 2,
          maxLength: 100,
          description: 'Device name must be a string between 2-100 characters'
        },
        brand: {
          bsonType: 'string',
          minLength: 2,
          maxLength: 50,
          description: 'Device brand must be a string between 2-50 characters'
        },
        state: {
          enum: ['available', 'in-use', 'inactive'],
          description: 'Device state must be one of: available, in-use, inactive'
        },
        creationTime: {
          bsonType: 'date',
          description: 'Creation time must be a valid date'
        }
      }
    }
  }
});

// Create indexes for better query performance
db.devices.createIndex({ 'name': 1 }, { unique: true });
db.devices.createIndex({ 'brand': 1 });
db.devices.createIndex({ 'state': 1 });
db.devices.createIndex({ 'creationTime': -1 });

print('MongoDB initialization completed successfully!');
print('Database: devicesdb');
print('User: devicesuser');
print('Sample devices created: ' + db.devices.countDocuments());