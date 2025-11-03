package pl.milczarek.taskmanger;

import org.springframework.boot.SpringApplication;

public class TestTaskmangerApplication {

	public static void main(String[] args) {
		SpringApplication.from(TaskmangerApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
