package ir.ac.aut.todo.repository;

import ir.ac.aut.todo.repository.memory.InMemoryTaskListRepository;

class InMemoryTaskListRepositoryTest extends TaskListRepositoryContract {
    @Override
    TaskListRepository createRepository() {
        return new InMemoryTaskListRepository();
    }
}
