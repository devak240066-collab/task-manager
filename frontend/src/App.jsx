import { useState } from 'react';
import { useTasks } from './hooks/useTasks';

function App() {
  const { tasks, loading, error, createTask, deleteTask, toggleComplete } = useTasks();
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!title.trim()) return;
    
    setSubmitting(true);
    try {
      await createTask(title, description);
      setTitle('');
      setDescription('');
    } catch (err) {
      console.error('Error creating task:', err);
    } finally {
      setSubmitting(false);
    }
  };

  const handleToggle = async (id, currentStatus) => {
    try {
      await toggleComplete(id, currentStatus);
    } catch (err) {
      console.error('Error toggling task:', err);
    }
  };

  const handleDelete = async (id) => {
    try {
      await deleteTask(id);
    } catch (err) {
      console.error('Error deleting task:', err);
    }
  };

  if (loading) {
    return (
      <div className="container">
        <div className="empty-state">
          <h3>Loading tasks...</h3>
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      <header>
        <h1>Real-Time Task Manager</h1>
        <p>Built with React, Spring Boot & Firebase</p>
        <div className="realtime-badge">
          <span className="dot"></span>
          <span>Real-time sync enabled</span>
        </div>
      </header>

      <form className="add-task-form" onSubmit={handleSubmit}>
        <h2>Add New Task</h2>
        <div className="form-group">
          <input
            type="text"
            placeholder="Task title..."
            value={title}
            onChange={(e) => setTitle(e.target.value)}
          />
        </div>
        <div className="form-group">
          <textarea
            placeholder="Task description (optional)..."
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            rows="3"
          />
        </div>
        <button type="submit" disabled={submitting || !title.trim()}>
          {submitting ? 'Adding...' : 'Add Task'}
        </button>
      </form>

      {error && (
        <div style={{ color: 'white', textAlign: 'center', marginBottom: '20px' }}>
          Error: {error}
        </div>
      )}

      <div className="tasks-list">
        {tasks.length === 0 ? (
          <div className="empty-state">
            <h3>No tasks yet!</h3>
            <p>Add your first task above to get started.</p>
          </div>
        ) : (
          tasks.map((task) => (
            <div key={task.id} className={`task-card ${task.completed ? 'completed' : ''}`}>
              <div
                className={`checkbox ${task.completed ? 'checked' : ''}`}
                onClick={() => handleToggle(task.id, task.completed)}
              />
              <div className="task-content">
                <div className="task-title">{task.title}</div>
                {task.description && (
                  <div className="task-description">{task.description}</div>
                )}
              </div>
              <div className="task-actions">
                <button
                  className="delete-btn"
                  onClick={() => handleDelete(task.id)}
                >
                  Delete
                </button>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}

export default App;
