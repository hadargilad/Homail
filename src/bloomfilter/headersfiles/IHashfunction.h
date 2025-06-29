#ifndef IHASHFUNCTION_H
#define IHASHFUNCTION_H

#include <string>
using namespace std;

class IHashfunction {
public:
    // hash apply
    virtual size_t hash(const string& data) const = 0;
    // destructor
    virtual ~IHashfunction() = default;
};

#endif // IHASHFUNCTION_H
