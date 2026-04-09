unit testing: basic testing method, only test based in a function/method level but not an integration level. It treat the function need to be tested as a white box, tested based upon "toys" but not actual objects or databases. Usually have edge tests, working or fail tests.

functional testing: Instead of a white box, functional testing treat the method or the function as a black box. We only focus on the correctness of output based on a certain input. Some companies like Ebay used functional testing intensively.

Integration testing: second basic testing. For example, in Java Spring, we have sprint boot testing. In this kind of testing, we integrate the method/function with a series of connected modules or services. And in this testing, we focus on whether this method or function and integrate with the environment service and module correctly.

Regression Testing: When middle stream function or method change take place, upstream and downstream modules and services may impacted. So we focus on the correctness of functionalities in the upstream and downstream.

Smoke Testing: testing based on http methods, like post get put. Some tools like postman may be useful.
Teacher's response is not accurate. It is more like an integration of hardware. If I power the function but the computer did not get running exhaustively, this test is passed.

Performance Testing: testing on the memory occupency and runtime. Can out function deal with 100 requests under 500ms?

Stress Testing: testing on the capacity of the function or method. If 1 million request were sent at the same time, is the system able to hold and functionality well?

A/B Testing: Teacher did not cover that in class. But simply, we test like control variables in scientific experiments. We have two options, and we judge which one is better. Usually we like experimenters to choose which one is a better option and will likely to choose th choice with the most popularity.

End-to-End Testing: usually done by QA. Simulate a real user, start from the beginning of the system to the final output of the system, check whether the behavior and output are correct.

User Acceptance Testing: pre-prod stage testing. Usually done by internal people (or external volunteers). It answers the question: Does our product fulfill customer's needs?

----------------------------------

Development: Software Engineers write tests, design system, write and debug on code, do the white box testing. After that, software engineers also need to pass CI/CD.

QA (Quality Assurance): QA is changed to software engineer in tests. QA test the functionality of the changes, whether there are errors, exceptions, or other system bugs. Now, QA need to write automated test scripts.

Pre-prod/Staging: a short period after QA but before system release. Changes are piped to be pushed onto production. At this stage, the data volumn and environmental settings should align with production and catch bugs caused by differences in the environments.

Production: Software System published to the market. Monitor and Rollback is the most significant mechanism. Can rollback when production fails.