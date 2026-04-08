import { initializeApp } from 'firebase/app';
import { getDatabase, ref, onValue, push, update, remove } from 'firebase/database';

const firebaseConfig = {
  apiKey: "AIzaSyCYBDdtfZrsFRd6U-8vsGwPvxCV950kgBA",
  authDomain: "real-time-file-manager.firebaseapp.com",
  projectId: "real-time-file-manager",
  storageBucket: "real-time-file-manager.firebasestorage.app",
  messagingSenderId: "179218518403",
  appId: "1:179218518403:web:b81f44e85c8090468e26b6",
  measurementId: "G-X3NEV2L1W4",
  databaseURL: "https://real-time-file-manager-default-rtdb.asia-southeast1.firebasedatabase.app"
};

const app = initializeApp(firebaseConfig);
export const database = getDatabase(app);

const TASKS_REF = ref(database, 'tasks');

export const firebaseService = {
  subscribeToTasks: (callback) => {
    return onValue(TASKS_REF, (snapshot) => {
      const tasks = [];
      if (snapshot.exists()) {
        snapshot.forEach((child) => {
          tasks.push({ id: child.key, ...child.val() });
        });
      }
      callback(tasks);
    });
  },

  addTask: async (task) => {
    const newTaskRef = push(TASKS_REF);
    await update(newTaskRef, {
      title: task.title,
      description: task.description,
      completed: false,
      createdAt: Date.now(),
      updatedAt: Date.now()
    });
    return { id: newTaskRef.key, ...task, completed: false };
  },

  updateTask: async (id, updates) => {
    const taskRef = ref(database, `tasks/${id}`);
    await update(taskRef, {
      ...updates,
      updatedAt: Date.now()
    });
  },

  deleteTask: async (id) => {
    const taskRef = ref(database, `tasks/${id}`);
    await remove(taskRef);
  },

  toggleComplete: async (id, currentStatus) => {
    const taskRef = ref(database, `tasks/${id}`);
    await update(taskRef, {
      completed: !currentStatus,
      updatedAt: Date.now()
    });
  }
};
