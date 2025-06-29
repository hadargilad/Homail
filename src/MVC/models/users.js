//user unique id
let idCounter = 0;

const users = [];

const getUser = (id) => users.find(u => u.id === id)

function getUserByEmail(email) {
  return users.find(u => u.email.toLowerCase() === email.toLowerCase()) || null;
}

const createUser = ({email, password, firstName, dateOfBirth, lastName='', gender='Unspecified', phoneNumber='', profilePicUrl = null}) => {

const newUser = { id: ++idCounter, email, password, firstName, dateOfBirth, lastName, gender, phoneNumber, profilePicUrl }
    users.push(newUser)
   return newUser
}

function updateUser(id, updates) {
  const index = users.findIndex(u => u.id === id);
  if (index !== -1) {
    if (updates.email !== undefined) users[index].email = updates.email;
    if (updates.password !== undefined) users[index].password = updates.password; 
    if (updates.firstName !== undefined) users[index].firstName = updates.firstName;
    if (updates.lastName !== undefined) users[index].lastName = updates.lastName;
    if (updates.dateOfBirth !== undefined) users[index].dateOfBirth = updates.dateOfBirth;
    if (updates.gender !== undefined) users[index].gender = updates.gender;
    if (updates.phoneNumber !== undefined) users[index].phoneNumber = updates.phoneNumber;
    if (updates.profilePicUrl !== undefined) users[index].profilePicUrl = updates.profilePicUrl;
    return users[index];
  }
  return null; 
}

function deleteUser(id) {
  const index = users.findIndex(u => u.id === id);
  if (index !== -1) {
    users.splice(index, 1); // remove 1 item at that index
    return true;
  }
  return false; // not found
}

function loginUser(email, password) {
  return users.find(u => u.email.toLowerCase() === email.toLowerCase() && u.password === password) || null;
}

module.exports = {
  getUser,
  getUserByEmail,
  createUser,
  updateUser,
  deleteUser, 
  loginUser
};
