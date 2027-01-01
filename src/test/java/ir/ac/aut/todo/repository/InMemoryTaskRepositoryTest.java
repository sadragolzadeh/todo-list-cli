package ir.ac.aut.todo.repository;

import ir.ac.aut.todo.repository.memory.InMemoryTaskRepository;

class InMemoryTaskRepositoryTest extends TaskRepositoryContract {
    @Override
    TaskRepository createRepository() {
        return new InMemoryTaskRepository();
    }
}
