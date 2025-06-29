#ifndef STDHASH_H
#define STDHASH_H

#include <string>
#include "IHashfunction.h"
using namespace std;

class StdHash : public IHashfunction {
private:
    int m_repeat; // how many times to apply std::hash internally
public:
    // Constructor: can optionally repeat hashing internally
    StdHash(int repeatCount); // 1 = std::hash once, 2 = std::hash twice...

    // Applies hashing (once or multiple times depending on repeatCount)
    size_t hash(const std::string& data) const override;

};

#endif // STDHASH_H
