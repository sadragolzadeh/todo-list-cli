package ir.ac.aut.todo.repository;

import ir.ac.aut.todo.repository.memory.InMemoryUserRepository;

class InMemoryUserRepositoryTest extends UserRepositoryContract {
    @Override
    UserRepository createRepository() {
        return new InMemoryUserRepository();
    }
}
