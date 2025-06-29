#include <gtest/gtest.h>
#include "../headersfiles/StdHash.h"
#include <functional> // (for std::hash)

using namespace std;
//tests if same hash function intitialized returns same output for same input
TEST(StdHashTest, SameInputSameOutput) {
    StdHash hash(1);
    string input = "hello";
    EXPECT_EQ(hash.hash(input), hash.hash(input));
}

//test if constructing once with one std:hash and and secondly with two std::hash the results are different
TEST(StdHashTest, MultipleHashProducesDifferentOutput) {
    StdHash hash1(1);//
    StdHash hash2(2);
    string input = "someverylongstringtoavoidcollision";
    EXPECT_NE(hash1.hash(input), hash2.hash(input));
}

//test if construncting with 2 actually brings back the hash function val applied twice
TEST(StdHashTest, DoubleHashMatchesManualDoubleHash) {
    StdHash hash(2);
    string input = "hello";

    std::hash<string> str_hasher;
    std::hash<size_t> size_t_hasher;

    size_t firstapply = str_hasher(input);
    size_t secondapply = str_hasher(std::to_string(firstapply));

    EXPECT_EQ(hash.hash(input), secondapply);
}

// very long url, expect no error
TEST(StdHashTest, LongStringHash) {
    StdHash hash(3);
    string longInput(10000, 'a');
    EXPECT_NO_THROW(hash.hash(longInput));
}

