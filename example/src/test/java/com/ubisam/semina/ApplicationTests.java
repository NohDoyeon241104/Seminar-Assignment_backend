package com.ubisam.semina;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.ubisam.semina.api.helloes.HelloRepository;
import com.ubisam.semina.domain.Hello;

import io.u2ware.common.data.jpa.repository.query.JpaSpecificationBuilder;
import static io.u2ware.common.docs.MockMvcRestDocs.is2xx;
import static io.u2ware.common.docs.MockMvcRestDocs.post;
import static io.u2ware.common.docs.MockMvcRestDocs.print;


@SpringBootTest
@AutoConfigureMockMvc //웹 테스트
class ApplicationTests {

	@Autowired
	private HelloRepository helloRepository;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() throws Exception {

		Hello h = new Hello();
		h.setName("name1");
		h.setEmail("abc@abc.com");
		helloRepository.save(h);
	}

	//웹 요청 Test
	@Test
	void contextLoad2() throws Exception {
		//perform : 요청 구간
		//andDo : 응답 구간(결과가 나오고 나서 무언가를 하고 싶을때)
		//andExpect : 검증 구간(결과를 기대하는 구간)

		Hello h = new Hello();
		h.setName("name1");
		h.setEmail("abc@abc.com");

		//Create
		mockMvc.perform(post("/api/helloes").content(h)).andDo(print()).andExpect(is2xx());

		//Read
		// mockMvc.perform(get("/api/helloes")).andDo(print()).andExpect(is2xx());
		// mockMvc.perform(get("/helloes/"+ h.getId())).andDo(print()).andExpect(is2xx());

		// h.setName("name2");
		// h.setEmail("abc1@abc1.com");

		//Update
		// mockMvc.perform(put("/helloes/1").content(h)).andDo(print()).andExpect(is2xx());

		//Delete
		// mockMvc.perform(delete("/helloes/1").content(h)).andDo(print()).andExpect(is2xx());

		//Read
		// mockMvc.perform(get("/helloes")).andDo(print()).andExpect(is2xx());
	}

	@Test
	void contextLoad3() throws Exception {
		JpaSpecificationBuilder<Hello> query = JpaSpecificationBuilder
			.of(Hello.class);
		query.where()
			.and().eq("name", "홍길동")
			.or().like("email", "abc@abc.com");
		//select * from hello where name = '홍길동' or email like 'abc@abc.com'
		//==============================================
		//select * from hello where 
		// (name = '홍길동' and email like 'abc@abc.com') 
		// or (email like 'abc2@abc.com')
		// query.where()
		// 	.andStart().and().eq("name", "홍길동")
		// 	.and().like("email", "abc@abc.com").andEnd()
		// 	.or().like("email", "abc2@abc.com");

		helloRepository.findAll(query.build());

        Hello h = new Hello();
        h.setKeyword("g");

        mockMvc.perform(post("/api/helloes/search")
            .content(h))
            .andDo(print())
            .andExpect(is2xx());
	}
	
}